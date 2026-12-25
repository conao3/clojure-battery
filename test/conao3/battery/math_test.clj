;; Original: Lib/test/test_math.py

(ns conao3.battery.math-test
  (:require
   [clojure.test :as t]
   [conao3.battery.math :as math-m]))

(defn- approx= [a b]
  (< (Math/abs (- (double a) (double b))) 1e-10))

(t/deftest test-constants
  (t/is (approx= 3.141592653589793 math-m/pi))
  (t/is (approx= 2.718281828459045 math-m/e))
  (t/is (approx= 6.283185307179586 math-m/tau))
  (t/is (Double/isInfinite math-m/inf))
  (t/is (Double/isNaN math-m/nan)))

(t/deftest test-sqrt
  (t/is (approx= 1.4142135623730951 (math-m/sqrt 2)))
  (t/is (approx= 2.0 (math-m/sqrt 4)))
  (t/is (approx= 3.0 (math-m/sqrt 9))))

(t/deftest test-floor-ceil-trunc
  (t/is (= 3 (math-m/floor 3.7)))
  (t/is (= -4 (math-m/floor -3.2)))
  (t/is (= 4 (math-m/ceil 3.2)))
  (t/is (= -3 (math-m/ceil -3.7)))
  (t/is (= 3 (math-m/trunc 3.7)))
  (t/is (= -3 (math-m/trunc -3.7))))

(t/deftest test-fabs
  (t/is (= 3.7 (math-m/fabs -3.7)))
  (t/is (= 3.7 (math-m/fabs 3.7))))

(t/deftest test-pow-exp-log
  (t/is (approx= 1024.0 (math-m/pow 2 10)))
  (t/is (approx= math-m/e (math-m/exp 1)))
  (t/is (approx= 1.0 (math-m/log math-m/e)))
  (t/is (approx= 3.0 (math-m/log2 8)))
  (t/is (approx= 2.0 (math-m/log10 100))))

(t/deftest test-trig
  (t/is (approx= 1.0 (math-m/sin (/ math-m/pi 2))))
  (t/is (approx= 1.0 (math-m/cos 0)))
  (t/is (approx= 1.0 (math-m/tan (/ math-m/pi 4))))
  (t/is (approx= (/ math-m/pi 2) (math-m/asin 1)))
  (t/is (approx= 0.0 (math-m/acos 1)))
  (t/is (approx= (/ math-m/pi 4) (math-m/atan 1))))

(t/deftest test-atan2
  (t/is (approx= (/ math-m/pi 2) (math-m/atan2 1 0)))
  (t/is (approx= math-m/pi (math-m/atan2 0 -1))))

(t/deftest test-hypot
  (t/is (approx= 5.0 (math-m/hypot 3 4)))
  (t/is (approx= 5.0 (math-m/hypot -3 -4))))

(t/deftest test-degrees-radians
  (t/is (approx= 180.0 (math-m/degrees math-m/pi)))
  (t/is (approx= math-m/pi (math-m/radians 180))))

(t/deftest test-isnan-isinf-isfinite
  (t/is (true? (math-m/isnan Double/NaN)))
  (t/is (false? (math-m/isnan 1.0)))
  (t/is (true? (math-m/isinf Double/POSITIVE_INFINITY)))
  (t/is (false? (math-m/isinf 1.0)))
  (t/is (true? (math-m/isfinite 1.0)))
  (t/is (false? (math-m/isfinite Double/NaN))))

(t/deftest test-factorial
  (t/is (= 1 (math-m/factorial 0)))
  (t/is (= 1 (math-m/factorial 1)))
  (t/is (= 120 (math-m/factorial 5)))
  (t/is (= 3628800 (math-m/factorial 10))))

(t/deftest test-gcd
  (t/is (= 4 (math-m/gcd 12 8)))
  (t/is (= 1 (math-m/gcd 7 5)))
  (t/is (= 6 (math-m/gcd 12 18))))

(t/deftest test-lcm
  (t/is (= 24 (math-m/lcm 8 12)))
  (t/is (= 35 (math-m/lcm 5 7))))

(t/deftest test-comb
  (t/is (= 10 (math-m/comb 5 2)))
  (t/is (= 1 (math-m/comb 5 0)))
  (t/is (= 1 (math-m/comb 5 5)))
  (t/is (= 0 (math-m/comb 5 6))))

(t/deftest test-perm
  (t/is (= 20 (math-m/perm 5 2)))
  (t/is (= 120 (math-m/perm 5)))
  (t/is (= 1 (math-m/perm 5 0))))

(t/deftest test-isclose
  (t/is (true? (math-m/isclose 1.0 1.0)))
  (t/is (true? (math-m/isclose 1.0 1.0000000001)))
  (t/is (false? (math-m/isclose 1.0 2.0))))

(t/deftest test-copysign
  (t/is (= -3.0 (math-m/copysign 3.0 -1.0)))
  (t/is (= 3.0 (math-m/copysign -3.0 1.0))))

(t/deftest test-log-with-base
  (t/is (approx= 3.0 (math-m/log 8 2)))
  (t/is (approx= 2.0 (math-m/log 100 10))))

(t/deftest test-hyperbolic
  (t/is (approx= 0.0 (math-m/sinh 0)))
  (t/is (approx= 1.0 (math-m/cosh 0)))
  (t/is (approx= 0.0 (math-m/tanh 0)))
  (t/is (approx= 0.0 (math-m/asinh 0)))
  (t/is (approx= 0.0 (math-m/atanh 0))))

(t/deftest test-log1p-expm1
  (t/is (approx= 0.0 (math-m/log1p 0)))
  (t/is (approx= 0.0 (math-m/expm1 0)))
  (t/is (approx= (Math/log 2.0) (math-m/log1p 1))))

(t/deftest test-prod-fsum
  (t/is (= 120 (math-m/prod [1 2 3 4 5])))
  (t/is (= 1 (math-m/prod [])))
  (t/is (approx= 6.0 (math-m/fsum [1.0 2.0 3.0]))))

(t/deftest test-modf-frexp
  (let [[_ int-part] (math-m/modf 3.7)]
    (t/is (integer? int-part)))
  (let [[m e] (math-m/frexp 8.0)]
    (t/is (approx= 0.5 m))
    (t/is (= 4 e))))

(t/deftest test-remainder-nextafter
  (t/is (approx= 1.0 (math-m/remainder 5.0 2.0)))
  (t/is (> (math-m/nextafter 1.0 2.0) 1.0))
  (t/is (< (math-m/nextafter 1.0 0.0) 1.0)))

(t/deftest test-acosh-ldexp-floordiv
  (t/is (approx= 0.0 (math-m/acosh 1.0)))
  (t/is (= 8.0 (math-m/ldexp 0.5 4)))
  (t/is (= 3 (math-m/floor-div 10 3)))
  (t/is (= -4 (math-m/floor-div -10 3))))

(t/deftest test-ulp
  ;; ulp(1.0) == machine epsilon
  (t/is (= (double (Math/ulp 1.0)) (math-m/ulp 1.0)))
  ;; ulp(inf) == inf
  (t/is (= Double/POSITIVE_INFINITY (math-m/ulp Double/POSITIVE_INFINITY)))
  ;; ulp(-x) == ulp(x)
  (t/is (= (math-m/ulp 1.0) (math-m/ulp -1.0)))
  ;; ulp(nan) is NaN
  (t/is (Double/isNaN (math-m/ulp Double/NaN))))

(t/deftest test-dist
  ;; 3-4-5 right triangle
  (t/is (approx= 5.0 (math-m/dist [0 0] [3 4])))
  ;; same point
  (t/is (approx= 0.0 (math-m/dist [1 2 3] [1 2 3])))
  ;; 3D distance
  (t/is (approx= (Math/sqrt 3.0) (math-m/dist [0 0 0] [1 1 1]))))

(t/deftest test-gcd-multiple
  (t/is (= 6 (math-m/gcd 12 18 24)))
  (t/is (= 1 (math-m/gcd 7 11 13)))
  (t/is (= 4 (math-m/gcd 4 4))))

(t/deftest test-lcm-multiple
  (t/is (= 12 (math-m/lcm 4 6)))
  (t/is (= 60 (math-m/lcm 4 6 10)))
  (t/is (= 5 (math-m/lcm 5 5))))

(t/deftest test-isclose-defaults
  (t/is (math-m/isclose 1.0 1.0))
  (t/is (math-m/isclose 1.0 1.0000000001))
  (t/is (not (math-m/isclose 1.0 2.0))))

(t/deftest test-isfinite
  (t/is (math-m/isfinite 1.0))
  (t/is (math-m/isfinite 0.0))
  (t/is (not (math-m/isfinite Double/POSITIVE_INFINITY)))
  (t/is (not (math-m/isfinite Double/NaN))))

(t/deftest test-comb-zero
  (t/is (= 1 (math-m/comb 5 0)))
  (t/is (= 1 (math-m/comb 5 5)))
  (t/is (= 5 (math-m/comb 5 1)))
  (t/is (= 10 (math-m/comb 5 2))))

(t/deftest test-perm
  (t/is (= 1 (math-m/perm 5 0)))
  (t/is (= 5 (math-m/perm 5 1)))
  (t/is (= 20 (math-m/perm 5 2)))
  (t/is (= 120 (math-m/perm 5 5))))

(t/deftest test-modf-truncates-toward-zero
  (t/is (= [0.7000000000000002 2] (math-m/modf 2.7)))
  (t/is (= [-0.7000000000000002 -2] (math-m/modf -2.7)))
  (t/is (= [0.0 1e300] (update (math-m/modf 1e300) 1 double)))
  (t/is (= "[-0.0 -3]" (pr-str (math-m/modf -3.0))))
  (t/is (= [0.0 ##Inf] (math-m/modf ##Inf)))
  (t/is (= "[-0.0 ##-Inf]" (pr-str (math-m/modf ##-Inf))))
  (t/is (every? math-m/isnan (math-m/modf ##NaN))))

(t/deftest test-integer-results-beyond-long
  (t/is (= 15511210043330985984000000N (math-m/factorial 25)))
  (t/is (= 100891344545564193334812497256N (math-m/comb 100 50)))
  (t/is (= 2210440498434925488635904000000N (math-m/perm 30 25)))
  (t/is (= 99999999980000000001N (math-m/prod [9999999999 9999999999])))
  (t/is (= 10 (math-m/gcd 100000000000000000000N 10)))
  (t/is (= 9223372036854775808N (math-m/gcd Long/MIN_VALUE 0)))
  (t/is (= 99999999970000000002N (math-m/lcm 9999999999 9999999998))))

(t/deftest test-combinatorics-reject-invalid-arguments
  (doseq [f [#(math-m/factorial -1) #(math-m/factorial 2.5) #(math-m/factorial 5.0)
             #(math-m/comb -1 0) #(math-m/comb 5 -1) #(math-m/comb 5.5 1)
             #(math-m/perm -1) #(math-m/perm -1 1) #(math-m/perm 5 -1)
             #(math-m/gcd 2.5 1) #(math-m/lcm 2.5 1)]]
    (t/is (thrown? clojure.lang.ExceptionInfo (f))))
  (t/is (= 0 (math-m/perm 3 5))))

(t/deftest test-gcd-lcm-small-arities-and-signs
  (t/is (= [0 5 0 1 5 0 12]
           [(math-m/gcd) (math-m/gcd -5) (math-m/gcd 0 0)
            (math-m/lcm) (math-m/lcm -5) (math-m/lcm 0 5) (math-m/lcm -4 6)])))

(t/deftest test-rounding-is-exact-for-large-values
  (t/is (= 99999999999999991611392N (math-m/floor 1e23)))
  (t/is (= -100000000000000000000N (math-m/ceil -1e20)))
  (t/is (= 100000000000000000000N (math-m/trunc 1e20)))
  (t/is (= 1152921504606846977 (math-m/floor 1152921504606846977)
           (math-m/ceil 1152921504606846977)))
  (doseq [f [math-m/floor math-m/ceil math-m/trunc]
          x [##NaN ##Inf ##-Inf]]
    (t/is (thrown? clojure.lang.ExceptionInfo (f x)))))

(t/deftest test-log2-exact-powers
  (doseq [k (range 63)]
    (t/is (= (double k) (math-m/log2 (bit-shift-left 1 k)))))
  (t/is (= -1074.0 (math-m/log2 Double/MIN_VALUE)))
  (t/is (= 3.321928094887362 (math-m/log2 10)))
  (t/is (= ##Inf (math-m/log2 ##Inf))))

(t/deftest test-hypot-dist-extremes
  (t/is (= 0.0 (math-m/hypot)))
  (t/is (= 3.0 (math-m/hypot -3)))
  (t/is (math-m/isclose 1.7320508075688773e200 (math-m/hypot 1e200 1e200 1e200)))
  (t/is (math-m/isclose 1.414213562373095e200 (math-m/dist [1e200 0] [0 1e200])))
  (t/is (= 0.0 (math-m/dist [] [])))
  (t/is (thrown? clojure.lang.ExceptionInfo (math-m/dist [1] [1 2]))))

(t/deftest test-fsum-is-exactly-rounded
  (t/is (= 1.0 (math-m/fsum (repeat 10 0.1))))
  (t/is (= 1.0 (math-m/fsum [1e16 1.0 -1e16])))
  (t/is (= 0.0 (math-m/fsum []) (math-m/fsum nil)))
  (t/is (= ##Inf (math-m/fsum [##Inf 1])))
  (t/is (math-m/isnan (math-m/fsum [##NaN 1])))
  (t/is (thrown? clojure.lang.ExceptionInfo (math-m/fsum [##Inf ##-Inf])))
  (t/is (thrown? clojure.lang.ExceptionInfo (math-m/fsum [1e308 1e308]))))

(t/deftest test-isclose-special-values
  (t/is (true? (math-m/isclose ##Inf ##Inf)))
  (t/is (false? (math-m/isclose ##Inf 1.0)))
  (t/is (false? (math-m/isclose ##-Inf ##Inf)))
  (t/is (false? (math-m/isclose ##NaN ##NaN)))
  (t/is (true? (math-m/isclose 1 2 0 ##Inf)))
  (t/is (thrown? clojure.lang.ExceptionInfo (math-m/isclose 1 1 -1))))

(t/deftest test-frexp-ldexp-extremes
  (t/is (= [##Inf 0] (math-m/frexp ##Inf)))
  (t/is (= "[##NaN 0]" (pr-str (math-m/frexp ##NaN))))
  (t/is (= "[-0.0 0]" (pr-str (math-m/frexp -0.0))))
  (t/is (= [0.5 -1073] (math-m/frexp Double/MIN_VALUE)))
  (t/is (= [-0.5 4] (math-m/frexp -8.0)))
  (t/is (= 2.0 (math-m/ldexp Double/MIN_VALUE 1075)))
  (t/is (= 8.98846567431158e307 (math-m/ldexp 0.5 1024)))
  (t/is (= Double/MIN_VALUE (math-m/ldexp 1.0 -1074)))
  (t/is (= 0.0 (math-m/ldexp 1.0 -100000000000000000000N)))
  (t/is (= 0.0 (math-m/ldexp 0.0 100000000000000000000N)))
  (t/is (= ##Inf (math-m/ldexp ##Inf 5)))
  (t/is (thrown? clojure.lang.ExceptionInfo (math-m/ldexp 0.5 1025)))
  (doseq [x [1.5 -2.75 1e300 Double/MIN_VALUE Double/MAX_VALUE]]
    (t/is (= x (apply math-m/ldexp (math-m/frexp x))))))

(t/deftest test-remainder-is-exact
  (t/is (= 5.0 (math-m/remainder 5 ##Inf)))
  (t/is (= 1.0 (math-m/remainder 1e20 3)))
  (t/is (= 1.0 (math-m/remainder -5.0 3.0))))

(t/deftest test-inverse-hyperbolic-extremes
  (t/are [expected actual] (math-m/isclose expected actual 1e-14)
    -23.7189981105004     (math-m/asinh -1e10)
    461.2101657793691     (math-m/asinh 1e200)
    1e-20                 (math-m/asinh 1e-20)
    -1.1947632172871092   (math-m/asinh -1.5)
    461.2101657793691     (math-m/acosh 1e200)
    0.9624236501192069    (math-m/acosh 1.5)
    1.4142136208675862e-5 (math-m/acosh (+ 1 1e-10))
    1e-20                 (math-m/atanh 1e-20)
    -0.5493061443340549   (math-m/atanh -0.5))
  (t/is (= ##-Inf (math-m/asinh ##-Inf)))
  (t/is (= "-0.0" (pr-str (math-m/asinh -0.0)) (pr-str (math-m/atanh -0.0)))))
