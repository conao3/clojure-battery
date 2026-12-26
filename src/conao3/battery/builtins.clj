;; Original: Lib/builtins.py (built-in module)

(ns conao3.battery.builtins
  (:refer-clojure :exclude [abs filter format hash map max min next range]))

(defn abs [x]
  (Math/abs (double x)))

(defn all [iterable]
  (every? identity iterable))

(defn any [iterable]
  (boolean (some identity iterable)))

(defn- radix-string [x prefix radix]
  (let [n (biginteger x)]
    (str (when (neg? n) "-") prefix (.toString (.abs n) radix))))

(defn bin [x]
  (radix-string x "0b" 2))

(defn bool [x]
  (boolean x))

(defn callable? [obj]
  (fn? obj))

(defn chr
  "Return a JVM character for a BMP code point, or a one-code-point
  string for a supplementary code point."
  [i]
  (when-not (and (integer? i) (<= 0 i Character/MAX_CODE_POINT))
    (throw (ex-info "chr requires an integer code point in range" {:value i})))
  (if (< i Character/MIN_SUPPLEMENTARY_CODE_POINT)
    (char i)
    (String. (Character/toChars (int i)))))

(defn divmod [a b]
  (if (and (integer? a) (integer? b))
    [(Math/floorDiv (long a) (long b)) (Math/floorMod (long a) (long b))]
    (let [q (Math/floor (/ (double a) (double b)))]
      [q (- a (* q b))])))

(defn enumerate
  ([iterable] (enumerate iterable 0))
  ([iterable start]
   (map-indexed (fn [i x] [(+ i start) x]) iterable)))

(defn filter [pred iterable]
  (clojure.core/filter (if (nil? pred) identity pred) iterable))

(defn format [value fmt-spec]
  (if (empty? fmt-spec)
    (str value)
    (java.lang.String/format (str "%" fmt-spec) (into-array Object [value]))))

(defn getattr
  ([obj name] (getattr obj name ::missing))
  ([obj name default]
   (let [v (if (map? obj)
              (get obj name ::missing)
              ::missing)]
     (if (= v ::missing)
       (if (= default ::missing)
         (throw (ex-info (str "Attribute not found: " name) {:attr name}))
         default)
       v))))

(defn hasattr [obj name]
  (and (map? obj) (contains? obj name)))

(defn hash [x]
  (clojure.core/hash x))

(defn hex [x]
  (radix-string x "0x" 16))

(defn id [x]
  (System/identityHashCode x))

(defn input
  ([] (read-line))
  ([prompt]
   (print prompt)
   (flush)
   (read-line)))

(defn isinstance [obj cls]
  (instance? cls obj))

(defn issubclass [cls parent]
  (isa? cls parent))

(defn iter
  ([iterable] (clojure.core/seq iterable))
  ([callable sentinel]
   (take-while #(not= % sentinel) (repeatedly callable))))

(defn- code-point-count [^String s]
  (.codePointCount s 0 (.length s)))

(defn len [x]
  (cond
    (string? x)  (code-point-count x)
    (counted? x) (count x)
    (instance? java.util.Collection x) (.size ^java.util.Collection x)
    :else (throw (ex-info (str "object has no len(): " (type x)) {}))))

(defn map [f & iterables]
  (apply clojure.core/map f iterables))

(defn- extremum [better? iterable key-fn]
  (clojure.core/reduce (fn [a b] (if (better? (compare (key-fn a) (key-fn b))) a b)) iterable))

(defn max
  ([iterable] (extremum pos? iterable identity))
  ([iterable & args]
   (if (keyword? (first args))
     (let [{:keys [key]} (apply hash-map args)]
       (extremum pos? iterable (or key identity)))
     (extremum pos? (cons iterable args) identity))))

(defn min
  ([iterable] (extremum neg? iterable identity))
  ([iterable & args]
   (if (keyword? (first args))
     (let [{:keys [key]} (apply hash-map args)]
       (extremum neg? iterable (or key identity)))
     (extremum neg? (cons iterable args) identity))))

(defn next
  ([it] (first it))
  ([it default]
   (if (seq it) (first it) default)))

(defn oct [x]
  (radix-string x "0o" 8))

(defn ord
  "Return the Unicode code point of a JVM character or a string containing
  exactly one code point."
  [c]
  (cond
    (char? c) (int c)
    (and (string? c) (= 1 (code-point-count c))) (.codePointAt ^String c 0)
    :else (throw (ex-info "ord requires a character or a one-code-point string"
                          {:value c}))))

(defn pow
  ([base exp] (Math/pow (double base) (double exp)))
  ([base exp modulus]
   (when-not (every? integer? [base exp modulus])
     (throw (ex-info "Three-argument pow requires integers" {})))
   (let [m (biginteger modulus)
         result (.modPow (biginteger base) (biginteger exp) (.abs m))]
     (if (and (neg? m) (pos? result)) (.add result m) result))))

(defn range
  ([stop] (clojure.core/range stop))
  ([start stop] (clojure.core/range start stop))
  ([start stop step] (clojure.core/range start stop step)))

(defn repr [x]
  (cond
    (string? x) (str "'" x "'")
    (nil? x) "None"
    (true? x) "True"
    (false? x) "False"
    :else (str x)))

(defn reversed [iterable]
  (clojure.core/reverse iterable))

(defn round
  ([x] (if (integer? x) x (bigint (Math/rint (double x)))))
  ([x ndigits]
   (if (integer? x)
     (if (neg? ndigits)
       (.toBigInteger (.setScale (bigdec x) ndigits java.math.RoundingMode/HALF_EVEN))
       x)
     ;; Round the exact binary value, including values just below a decimal tie.
     (let [value (double x)]
       (cond
         (or (> ndigits 323) (not (Double/isFinite value))) value
         (< ndigits -308) (Math/copySign 0.0 value)
         :else (Math/copySign (.doubleValue (.setScale (BigDecimal. value) ndigits
                                                       java.math.RoundingMode/HALF_EVEN))
                              value))))))

(defn setattr [obj name value]
  (if (map? obj)
    (assoc obj name value)
    (throw (ex-info "setattr not supported on this type" {:type (type obj)}))))

(defn sorted
  ([iterable] (clojure.core/sort iterable))
  ([iterable {:keys [key reverse]}]
   (let [keyed (if key (clojure.core/sort-by key iterable) (clojure.core/sort iterable))]
     (if reverse (clojure.core/reverse keyed) keyed))))

(defn sum
  ([iterable] (clojure.core/reduce + 0 iterable))
  ([iterable start] (clojure.core/reduce + start iterable)))

(defn vars
  ([] (into {} (clojure.core/ns-publics *ns*)))
  ([obj] (if (map? obj) obj (into {} (clojure.core/ns-publics (find-ns (symbol (str obj))))))))

(defn zip [& iterables]
  (apply clojure.core/map vector iterables))
