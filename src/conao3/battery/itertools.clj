(ns conao3.battery.itertools
  (:refer-clojure :exclude [count cycle filter map repeat]))

(defn accumulate
  ([coll] (if-let [s (seq coll)] (reductions + s) []))
  ([coll func] (if-let [s (seq coll)] (reductions func s) []))
  ([coll func initial] (reductions func initial coll)))

(defn- require-positive-size [n]
  (when-not (and (integer? n) (pos? n))
    (throw (ex-info "n must be a positive integer" {:n n}))))

(defn batched
  "Yield vectors of up to n items. With :strict true, throw when an
  incomplete final batch is realized."
  [coll n & {:keys [strict]}]
  (require-positive-size n)
  (letfn [(step [coll]
            (lazy-seq
             (let [[batch tail]
                   (loop [remaining coll batch []]
                     (if (= n (clojure.core/count batch))
                       [batch remaining]
                       (if-let [s (seq remaining)]
                         (recur (rest s) (conj batch (first s)))
                         [batch nil])))]
               (when (seq batch)
                 (when (and strict (not= n (clojure.core/count batch)))
                   (throw (ex-info "batched: incomplete batch"
                                   {:expected n :actual (clojure.core/count batch)})))
                 (cons batch (step tail))))))]
    (step coll)))

(defn chain-from-iterable
  "Lazily concatenate collections, advancing the outer sequence only
  when the current collection is exhausted."
  [colls]
  (letfn [(step [colls]
            (lazy-seq
             (loop [remaining colls]
               (when-let [s (seq remaining)]
                 (if-let [items (seq (first s))]
                   (concat items (step (rest s)))
                   (recur (rest s)))))))]
    (step colls)))

(defn chain [& colls]
  (chain-from-iterable colls))

(defn- require-nonnegative-length [r]
  (when-not (and (integer? r) (not (neg? r)))
    (throw (ex-info "r must be a non-negative integer" {:r r}))))

(defn combinations [coll r]
  (require-nonnegative-length r)
  (let [pool (vec coll)
        n (clojure.core/count pool)]
    (cond
      (= r 0) [[]]
      (> r n) []
      :else
      (for [i (range n)
            rest-combo (combinations (subvec pool (inc i)) (dec r))]
        (vec (cons (nth pool i) rest-combo))))))

(defn combinations-with-replacement [coll r]
  (require-nonnegative-length r)
  (let [pool (vec coll)]
    (cond
      (= r 0) [[]]
      (empty? pool) []
      :else
      (for [i (range (clojure.core/count pool))
            rest-combo (combinations-with-replacement (subvec pool i) (dec r))]
        (vec (cons (nth pool i) rest-combo))))))

(defn permutations [coll r]
  (require-nonnegative-length r)
  (let [pool (vec coll)
        n (clojure.core/count pool)]
    (cond
      (> r n) []
      (= r 0) [[]]
      :else
      (for [i (range n)
            perm (permutations (vec (concat (subvec pool 0 i) (subvec pool (inc i)))) (dec r))]
        (vec (cons (nth pool i) perm))))))

(defn combinatorics [coll r]
  (combinations coll r))

(defn compress [data selectors]
  (->> (clojure.core/map vector data selectors)
       (clojure.core/filter second)
       (clojure.core/map first)))

(defn count
  ([] (iterate inc 0))
  ([start] (iterate inc start))
  ([start step]
   (if (zero? step)
     (clojure.core/repeat start)
     (iterate #(+ % step) start))))

(defn cycle [coll]
  (clojure.core/cycle coll))

(defn groupby
  ([coll] (groupby coll identity))
  ([coll keyfn]
   (->> coll
        (partition-by keyfn)
        (clojure.core/map (fn [group] [(keyfn (first group)) group])))))

(defn filter [pred coll]
  (clojure.core/filter pred coll))

(defn filterfalse [pred coll]
  (remove pred coll))

(defn zip [& colls]
  (if (empty? colls)
    []
    (apply clojure.core/map vector colls)))

(defn zip-longest [& args]
  (let [n (clojure.core/count args)
        has-fillvalue? (and (>= n 2) (= :fillvalue (nth args (- n 2))))
        [colls fillvalue] (if has-fillvalue?
                            [(take (- n 2) args) (last args)]
                            [args nil])]
    (doseq [c colls]
      (when-not (seqable? c)
        (throw (ex-info "zip-longest requires iterables" {}))))
    (if (empty? colls)
      []
      (letfn [(step [colls]
                (lazy-seq
                 (let [seqs (mapv seq colls)]
                   (when (some some? seqs)
                     (cons (mapv #(if (some? %) (first %) fillvalue) seqs)
                           (step (mapv #(when (some? %) (rest %)) seqs)))))))]
        (step colls)))))

(defn sliding-window
  "Lazily yield overlapping vectors of n consecutive items, one position
  apart. Yield only complete windows."
  [coll n]
  (require-positive-size n)
  (clojure.core/map vec (partition n 1 coll)))

(defn pairwise [coll]
  (sliding-window coll 2))

(defn product [& colls]
  (reduce (fn [acc coll]
            (for [a acc b coll]
              (conj a b)))
          [[]]
          colls))

(defn repeat
  ([elem] (clojure.core/repeat elem))
  ([elem n]
   (if (<= n 0)
     []
     (clojure.core/repeat n elem))))

(defn map [func & colls]
  (apply clojure.core/map func colls))

(defn starmap [func coll]
  (clojure.core/map #(apply func %) coll))

(defn islice
  "Lazily yield items at indices from start (inclusive) to stop
  (exclusive), advancing by step. Nil start and step default to 0 and 1;
  nil stop leaves the slice unbounded."
  ([coll stop] (islice coll nil stop nil))
  ([coll start stop] (islice coll start stop nil))
  ([coll start stop step]
   (let [start (if (nil? start) 0 start)
         step (if (nil? step) 1 step)]
     (doseq [[arg n] [[:start start] [:stop stop]]]
       (when-not (or (nil? n) (and (integer? n) (not (neg? n))))
         (throw (ex-info "islice indices must be non-negative integers or nil"
                         {:argument arg :value n}))))
     (when-not (and (integer? step) (pos? step))
       (throw (ex-info "islice step must be a positive integer or nil"
                       {:step step})))
     ;; A fully realized slice skips through start even when stop is smaller.
     (take-nth step (drop start (if (nil? stop) coll (take (max start stop) coll)))))))

(defn takewhile [pred coll]
  (take-while pred coll))

(defn dropwhile [pred coll]
  (drop-while pred coll))

(defn tee
  ([coll] (tee coll 2))
  ([coll n]
   (let [s (seq coll)]
     (vec (clojure.core/repeat n s)))))
