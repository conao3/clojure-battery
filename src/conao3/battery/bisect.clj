(ns conao3.battery.bisect)

(defn- parse-opts [args]
  (if (or (empty? args) (keyword? (first args)))
    (apply hash-map args)
    (let [[lo hi & rest] args]
      (cond-> (if (seq rest) (apply hash-map rest) {})
        (some? lo) (assoc :lo lo)
        (some? hi) (assoc :hi hi)))))

(defn- key-function [opts]
  (let [key-fn (:key opts)]
    (cond
      (nil? key-fn) identity
      (ifn? key-fn) key-fn
      :else (throw (ex-info "key must be callable" {:key key-fn})))))

(defn- validate-sequence! [a]
  (when-not (sequential? a)
    (throw (ex-info (str "a must be a sequence, got " (type a)) {:a a}))))

(defn- insertion-index [a x {:keys [lo hi] :or {lo 0}} key-fn move-right?]
  (when (neg? lo)
    (throw (ex-info "lo must be non-negative" {:lo lo})))
  (loop [lo lo hi (if (nil? hi) (count a) hi)]
    (if (< lo hi)
      (let [mid (+ lo (quot (- hi lo) 2))]
        (if (move-right? (compare (key-fn (nth a mid)) x))
          (recur (inc mid) hi)
          (recur lo mid)))
      lo)))

(defn- bisect-index [a x args move-right?]
  (validate-sequence! a)
  (let [opts (parse-opts args)]
    (insertion-index a x opts (key-function opts) move-right?)))

(defn bisect-left
  "Return the insertion index before any equal keys. :key is applied to
  the sequence's elements, not to the search value x."
  [a x & args]
  (bisect-index a x args neg?))

(defn bisect-right
  "Return the insertion index after any equal keys. :key is applied to
  the sequence's elements, not to the search value x."
  [a x & args]
  (bisect-index a x args #(not (pos? %))))

(defn- insert [a x args move-right?]
  (let [opts (parse-opts args)
        key-fn (key-function opts)
        insert-into (fn [items]
                      (validate-sequence! items)
                      (let [v (vec items)
                            i (insertion-index v (key-fn x) opts key-fn move-right?)]
                        (into (conj (subvec v 0 i) x) (subvec v i))))]
    (if (instance? clojure.lang.Atom a)
      (swap! a insert-into)
      (do
        (validate-sequence! a)
        (insertion-index a (key-fn x) opts key-fn move-right?)
        nil))))

(defn insort-left
  "Insert x before equal keys in an atom holding a sorted sequence.
  :key is applied to x for comparison; the value inserted is still x."
  [a x & args]
  (insert a x args neg?))

(defn insort-right
  "Insert x after equal keys in an atom holding a sorted sequence.
  :key is applied to x for comparison; the value inserted is still x."
  [a x & args]
  (insert a x args #(not (pos? %))))

(def insort insort-right)
(def bisect bisect-right)
