(ns conao3.battery.json
  (:require [clojure.string]))

(defn- escape-string [s ensure-ascii]
  (let [sb (StringBuilder.)]
    (.append sb \")
    (doseq [c s]
      (case c
        \" (.append sb "\\\"")
        \\ (.append sb "\\\\")
        \newline (.append sb "\\n")
        \return (.append sb "\\r")
        \tab (.append sb "\\t")
        \backspace (.append sb "\\b")
        \formfeed (.append sb "\\f")
        (if (or (< (int c) 32) (and ensure-ascii (> (int c) 126)))
          (.append sb (format "\\u%04x" (int c)))
          (.append sb c))))
    (.append sb \")
    (.toString sb)))

(defn- float-string
  "Format a float as Python's float repr does: positional notation for
  decimal exponents from -4 through 15, scientific notation otherwise."
  [x]
  (let [d (double x)]
    (cond
      (Double/isNaN d) "NaN"
      (Double/isInfinite d) (if (pos? d) "Infinity" "-Infinity")
      (zero? d) (str d)
      :else
      ;; Double/toString keeps two digits for subnormals that need only one.
      (let [decimal (BigDecimal. (str x))
            shorter (.round decimal (java.math.MathContext. 1))
            decimal (.stripTrailingZeros
                     (if (== d (.doubleValue shorter)) shorter decimal))
            exponent (- (.precision decimal) (.scale decimal) 1)]
        (if (<= -4 exponent 15)
          (let [s (.toPlainString decimal)]
            (if (clojure.string/includes? s ".") s (str s ".0")))
          (let [digits (str (.abs (.unscaledValue decimal)))]
            (str (when (neg? d) "-")
                 (subs digits 0 1)
                 (when (> (count digits) 1) (str "." (subs digits 1)))
                 (if (neg? exponent) "e-" "e+")
                 (format "%02d" (abs exponent)))))))))

(defn- scalar-string
  "Return the JSON text of nil, a boolean or a number, or nil for any
  other value."
  [v]
  (cond
    (nil? v)     "null"
    (boolean? v) (str v)
    (integer? v) (str v)
    (float? v)   (float-string v)
    (ratio? v)   (float-string (double v))
    (decimal? v) (str v)))

(defn- key-string [k]
  (cond
    (string? k) k
    (instance? clojure.lang.Named k) (name k)
    :else (or (scalar-string k)
              (throw (ex-info (str "keys must be strings, named values, numbers, booleans or nil, not "
                                   (type k))
                              {:key k})))))

(defn- wrap-items [open close items {:keys [indent item-sep]} depth]
  (if (empty? items)
    (str open close)
    (let [newline-at #(when indent (apply str "\n" (repeat % indent)))
          inner (newline-at (inc depth))]
      (str open inner
           (clojure.string/join (str item-sep inner) items)
           (newline-at depth) close))))

(defn- dumps-value [v {:keys [sort-keys kv-sep ensure-ascii] :as opts} depth]
  (cond
    (string? v) (escape-string v ensure-ascii)
    (map? v) (wrap-items "{" "}"
                         (map (fn [[k item]]
                                (str (escape-string (key-string k) ensure-ascii)
                                     kv-sep
                                     (dumps-value item opts (inc depth))))
                              (if sort-keys (sort-by key v) v))
                         opts depth)
    (sequential? v) (wrap-items "[" "]"
                                (map #(dumps-value % opts (inc depth)) v)
                                opts depth)
    :else (or (scalar-string v)
              (throw (ex-info (str "Object of type " (type v) " is not JSON serializable")
                              {:value v})))))

(defn dumps
  "Serialize obj to a JSON string. :indent is a number of spaces or a
  string repeated per nesting level. :separators is [item-separator
  key-separator]. With :ensure-ascii true, the default, all characters
  outside printable ASCII are escaped. NaN and infinities are written as
  NaN, Infinity and -Infinity."
  [obj & {:keys [indent sort-keys separators ensure-ascii]
          :or {ensure-ascii true}}]
  (let [[item-sep kv-sep] separators]
    (dumps-value obj
                 {:indent (if (integer? indent) (apply str (repeat indent " ")) indent)
                  :sort-keys sort-keys
                  :item-sep (or item-sep (if indent "," ", "))
                  :kv-sep (or kv-sep ": ")
                  :ensure-ascii ensure-ascii}
                 0)))

(defn dump [obj f & opts]
  (.write f ^String (apply dumps obj opts)))

(defn- skip-ws [^String s ^long i]
  (loop [j i]
    (if (and (< j (count s)) (contains? #{\space \tab \newline \return} (.charAt s j)))
      (recur (inc j))
      j)))

(defn- parse-string [^String s ^long start]
  (when-not (= (.charAt s start) \")
    (throw (ex-info "Expected a string in double quotes" {:pos start})))
  (let [sb (StringBuilder.)]
    (loop [i (inc start)]
      (if (>= i (count s))
        (throw (ex-info "Unterminated string" {}))
        (let [c (.charAt s i)]
          (cond
            (= c \")  [(.toString sb) (inc i)]
            (= c \\)  (let [nc (.charAt s (inc i))]
                        (.append sb (case nc
                                      \" \"
                                      \\ \\
                                      \/ \/
                                      \n \newline
                                      \r \return
                                      \t \tab
                                      \b \backspace
                                      \f \formfeed
                                      \u (let [hex (subs s (+ i 2) (+ i 6))]
                                           (when-not (re-matches #"[0-9a-fA-F]{4}" hex)
                                             (throw (ex-info "Invalid \\uXXXX escape" {:pos i})))
                                           (char (Integer/parseInt hex 16)))
                                      (throw (ex-info "Invalid \\escape" {:pos i}))))
                        (if (= nc \u)
                          (recur (+ i 6))
                          (recur (+ i 2))))
            (< (int c) 32) (throw (ex-info "Invalid control character" {:pos i}))
            :else      (do (.append sb c) (recur (inc i)))))))))

(def ^:private number-re
  #"(-?(?:0|[1-9][0-9]*))(\.[0-9]+)?([eE][-+]?[0-9]+)?")

(defn- parse-number [^String s ^long i]
  (let [m (doto (re-matcher number-re s) (.region i (count s)))]
    (when-not (.lookingAt m)
      (throw (ex-info "Invalid number" {:pos i})))
    [(if (or (.group m 2) (.group m 3))
       (Double/parseDouble (.group m))
       (let [n (BigInteger. (.group m 1))]
         (if (< (.bitLength n) 64) (.longValue n) (bigint n))))
     (.end m)]))

(declare parse-value)

(defn- parse-array [^String s ^long i]
  (let [i (skip-ws s (inc i))]
    (if (= (.charAt s i) \])
      [[] (inc i)]
      (loop [j i result []]
        (let [[v j] (parse-value s j)
              j     (skip-ws s j)]
          (cond
            (= (.charAt s j) \,) (recur (skip-ws s (inc j)) (conj result v))
            (= (.charAt s j) \]) [(conj result v) (inc j)]
            :else (throw (ex-info "Expected , or ]" {:pos j}))))))))

(defn- parse-object [^String s ^long i]
  (let [i (skip-ws s (inc i))]
    (if (= (.charAt s i) \})
      [{} (inc i)]
      (loop [j i result {}]
        (let [j     (skip-ws s j)
              [k j] (parse-string s j)
              j     (skip-ws s j)
              _     (when (not= (.charAt s j) \:) (throw (ex-info "Expected :" {:pos j})))
              j     (skip-ws s (inc j))
              [v j] (parse-value s j)
              j     (skip-ws s j)
              result (assoc result k v)]
          (cond
            (= (.charAt s j) \,) (recur (skip-ws s (inc j)) result)
            (= (.charAt s j) \}) [result (inc j)]
            :else (throw (ex-info "Expected , or }" {:pos j}))))))))

(defn- parse-value [^String s ^long i]
  (let [i (skip-ws s i)]
    (when (>= i (count s))
      (throw (ex-info "Unexpected end of input" {})))
    (let [c (.charAt s i)]
      (cond
        (= c \") (parse-string s i)
        (= c \[) (parse-array s i)
        (= c \{) (parse-object s i)
        (= c \t) (if (= (subs s i (+ i 4)) "true")  [true  (+ i 4)] (throw (ex-info "Invalid token" {})))
        (= c \f) (if (= (subs s i (+ i 5)) "false") [false (+ i 5)] (throw (ex-info "Invalid token" {})))
        (= c \n) (if (= (subs s i (+ i 4)) "null")  [nil   (+ i 4)] (throw (ex-info "Invalid token" {})))
        (.startsWith s "NaN" i)       [##NaN (+ i 3)]
        (.startsWith s "Infinity" i)  [##Inf (+ i 8)]
        (.startsWith s "-Infinity" i) [##-Inf (+ i 9)]
        (or (= c \-) (<= (int \0) (int c) (int \9))) (parse-number s i)
        :else (throw (ex-info (str "Unexpected character: " c) {:pos i}))))))

(defn loads [s]
  (let [^String s (if (bytes? s) (String. ^bytes s "UTF-8") (str s))]
    (when (zero? (count s))
      (throw (ex-info "Expecting value: line 1 column 1 (char 0)" {})))
    (try
      (let [[v i] (parse-value s 0)
            i     (skip-ws s i)]
        (when (< i (count s))
          (throw (ex-info "Extra data after JSON" {:pos i})))
        v)
      (catch clojure.lang.ExceptionInfo e (throw e))
      (catch Exception e
        (throw (ex-info (str "JSONDecodeError: " (.getMessage e)) {} e))))))

(defn load [f]
  (loads (slurp f)))
