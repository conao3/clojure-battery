(ns conao3.battery.math)

(def pi Math/PI)
(def e Math/E)
(def tau (* 2.0 Math/PI))
(def inf Double/POSITIVE_INFINITY)
(def nan Double/NaN)

(defn- require-integer [x]
  (when-not (integer? x)
    (throw (ex-info "argument must be an integer" {:type :type-error :value x})))
  x)

(defn- require-nonnegative-integer [x]
  (when (neg? (require-integer x))
    (throw (ex-info "argument must be a non-negative integer" {:type :value-error :value x})))
  x)

(defn- magnitude [n]
  (if (neg? n) (-' n) n))

(defn- integral-double->integer [^double d]
  (when-not (Double/isFinite d)
    (throw (ex-info "cannot convert a NaN or infinity to an integer" {:value d})))
  (if (< (Math/abs d) 9.223372036854775808e18)
    (long d)
    (bigint (.toBigInteger (BigDecimal. d)))))

(defn sqrt [x] (Math/sqrt (double x)))
(defn floor [x]
  (if (integer? x) x (integral-double->integer (Math/floor (double x)))))

(defn ceil [x]
  (if (integer? x) x (integral-double->integer (Math/ceil (double x)))))

(defn trunc [x]
  (cond
    (integer? x) x
    (float? x) (let [d (double x)]
                 (integral-double->integer (if (neg? d) (Math/ceil d) (Math/floor d))))
    :else (bigint x)))

(defn fabs [x] (Math/abs (double x)))
(defn pow [x y] (Math/pow (double x) (double y)))
(defn exp [x] (Math/exp (double x)))

(defn log
  ([x] (Math/log (double x)))
  ([x base] (/ (Math/log (double x)) (Math/log (double base)))))

(defn log10 [x] (Math/log10 (double x)))
(defn log1p [x] (Math/log1p (double x)))
(defn expm1 [x] (Math/expm1 (double x)))

(defn sin [x]  (Math/sin (double x)))
(defn cos [x]  (Math/cos (double x)))
(defn tan [x]  (Math/tan (double x)))
(defn asin [x] (Math/asin (double x)))
(defn acos [x] (Math/acos (double x)))
(defn atan [x] (Math/atan (double x)))
(defn atan2 [y x] (Math/atan2 (double y) (double x)))

(defn sinh [x]  (Math/sinh (double x)))
(defn cosh [x]  (Math/cosh (double x)))
(defn tanh [x]  (Math/tanh (double x)))
(def ^:private ln2 (Math/log 2.0))

(defn asinh [x]
  (let [d (double x)
        a (Math/abs d)]
    (Math/copySign
     (double (if (> a 1e8)
               (+ (Math/log a) ln2)
               (let [square (* a a)]
                 (Math/log1p (+ a (/ square (+ 1.0 (Math/sqrt (+ square 1.0)))))))))
     d)))

(defn acosh [x]
  (let [d (double x)]
    (if (> d 1e8)
      (+ (Math/log d) ln2)
      (let [t (- d 1.0)]
        (Math/log1p (+ t (Math/sqrt (+ (* 2.0 t) (* t t)))))))))

(defn atanh [x]
  (let [d (double x)
        a (Math/abs d)]
    (Math/copySign (* 0.5 (Math/log1p (/ (* 2.0 a) (- 1.0 a)))) d)))

(defn degrees [x] (* (double x) (/ 180.0 Math/PI)))
(defn radians [x] (* (double x) (/ Math/PI 180.0)))

(defn hypot [& coordinates]
  (reduce #(Math/hypot (double %1) (double %2)) 0.0 coordinates))

(defn isnan [x] (Double/isNaN (double x)))
(defn isinf [x] (Double/isInfinite (double x)))
(defn isfinite [x] (and (not (Double/isNaN (double x))) (not (Double/isInfinite (double x)))))
(defn isclose
  ([a b] (isclose a b 1e-9 0.0))
  ([a b rel-tol] (isclose a b rel-tol 0.0))
  ([a b rel-tol abs-tol]
   (when (or (neg? rel-tol) (neg? abs-tol))
     (throw (ex-info "tolerances must be non-negative" {:rel-tol rel-tol :abs-tol abs-tol})))
   (let [a (double a)
         b (double b)]
     (cond
       (== a b) true
       (or (Double/isInfinite a) (Double/isInfinite b)) false
       :else (<= (Math/abs (- a b))
                 (max (* rel-tol (max (Math/abs a) (Math/abs b))) abs-tol))))))

(defn factorial [n]
  (reduce *' (range 1 (inc (require-nonnegative-integer n)))))

(defn gcd [& integers]
  (reduce (fn [a b]
            (loop [a a b (require-integer b)]
              (if (zero? b) (magnitude a) (recur b (rem a b)))))
          0
          integers))

(defn lcm [& integers]
  (reduce (fn [a b]
            (if (zero? (require-integer b))
              0
              (*' (quot a (gcd a b)) (magnitude b))))
          1
          integers))

(defn comb [n k]
  (let [n (require-nonnegative-integer n)
        k (require-nonnegative-integer k)]
    (if (> k n)
      0
      (reduce (fn [result i] (/ (*' result (- n i)) (inc i)))
              1
              (range (min k (- n k)))))))

(defn perm
  ([n] (factorial n))
  ([n k]
   (let [n (require-nonnegative-integer n)
         k (require-nonnegative-integer k)]
     (if (> k n)
       0
       (reduce *' (range (inc (- n k)) (inc n)))))))

(defn prod [iterable]
  (reduce *' 1 iterable))

(defn fsum
  "Return the sum of the numbers as a double, rounding only the exact
  total."
  [iterable]
  (let [doubles (mapv double iterable)]
    (if (every? isfinite doubles)
      (let [total (Double/parseDouble (str (reduce #(.add ^BigDecimal %1 (BigDecimal. (double %2)))
                                                   BigDecimal/ZERO
                                                   doubles)))]
        (when (Double/isInfinite total)
          (throw (ex-info "overflow in fsum" {:type :overflow-error})))
        total)
      (let [specials (remove isfinite doubles)]
        (when (and (some #{##Inf} specials) (some #{##-Inf} specials))
          (throw (ex-info "-inf + inf in fsum" {:type :value-error})))
        (reduce + specials)))))

(defn copysign [x y]
  (Math/copySign (double x) (double y)))

(defn frexp
  "Return [m e] such that x equals m * 2^e and the magnitude of m is at
  least 0.5 and less than 1. Zeros, NaN and infinities are returned with
  exponent 0."
  [x]
  (let [d (double x)]
    (cond
      (or (zero? d) (not (Double/isFinite d))) [d 0]
      (< (Math/abs d) Double/MIN_NORMAL) (let [[m e] (frexp (Math/scalb d (int 54)))]
                                           [m (- e 54)])
      :else (let [e (inc (Math/getExponent d))]
              [(Math/scalb d (int (- e))) e]))))

(defn ldexp
  "Return x * 2^i, throwing when a finite x overflows."
  [x i]
  (let [d (double x)
        ;; Scaling by 2^2200 already takes every finite double to its limit.
        result (Math/scalb d (int (max -2200 (min 2200 i))))]
    (when (and (Double/isInfinite result) (not (Double/isInfinite d)))
      (throw (ex-info "math range error" {:type :overflow-error :x x :i i})))
    result))

(defn log2 [x]
  (let [d (double x)]
    (if (and (pos? d) (Double/isFinite d))
      (let [[m e] (frexp d)]
        ;; Adding logarithms of opposite sign would lose precision near 1.
        (if (>= d 1.0)
          (+ (/ (Math/log (* 2.0 m)) ln2) (dec e))
          (+ (/ (Math/log m) ln2) e)))
      (Math/log d))))

(defn modf
  "Return [fractional-part integer-part], truncating toward zero. The
  fractional part keeps the sign of x. The integer part is an integer for
  finite x, and x itself for NaN and infinities."
  [x]
  (let [d (double x)]
    (cond
      (Double/isNaN d) [d d]
      (Double/isInfinite d) [(Math/copySign 0.0 d) d]
      :else (let [i (trunc d)]
              [(Math/copySign (- d (double i)) d) i]))))

(defn remainder [x y]
  (Math/IEEEremainder (double x) (double y)))

(defn floor-div [x y]
  (Math/floorDiv (long x) (long y)))

(defn nextafter [x y]
  (Math/nextAfter (double x) (double y)))

(defn ulp [x]
  (Math/ulp (double x)))

(defn dist [p q]
  (when-not (= (count p) (count q))
    (throw (ex-info "both points must have the same number of dimensions"
                    {:type :value-error :p p :q q})))
  (apply hypot (map #(- (double %1) (double %2)) p q)))
