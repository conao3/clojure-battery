;; Original: Lib/test/test_json.py

(ns conao3.battery.json-test
  (:require
   [clojure.string]
   [clojure.test :as t]
   [conao3.battery.json :as json-m]))

(t/deftest test-cold-load
  ;; clojure.main can preload clojure.string. Isolate namespace changes in a child JVM.
  (let [expr "(dosync (alter @#'clojure.core/*loaded-libs* disj 'clojure.string))
              (require 'conao3.battery.json)
              (assert (contains? (loaded-libs) 'clojure.string))
              (assert (= \"[1.0, 2]\" (conao3.battery.json/dumps [1.0 2])))"
        process (-> (ProcessBuilder. ["java" "-cp" (System/getProperty "java.class.path")
                                      "clojure.main" "-e" expr])
                    (.redirectErrorStream true)
                    (.start))
        output (slurp (.getInputStream process))]
    (t/is (zero? (.waitFor process)) output)))

(t/deftest test-dumps-primitives
  (t/is (= "null" (json-m/dumps nil)))
  (t/is (= "true" (json-m/dumps true)))
  (t/is (= "false" (json-m/dumps false)))
  (t/is (= "42" (json-m/dumps 42)))
  (t/is (= "\"hello\"" (json-m/dumps "hello"))))

(t/deftest test-dumps-list
  (t/is (= "[1, 2, 3]" (json-m/dumps [1 2 3])))
  (t/is (= "[]" (json-m/dumps []))))

(t/deftest test-dumps-map
  (let [result (json-m/dumps {"a" 1 "b" 2} :sort-keys true)]
    (t/is (= "{\"a\": 1, \"b\": 2}" result))))

(t/deftest test-dumps-nested
  (t/is (= "{\"x\": {\"y\": \"z\"}}" (json-m/dumps {"x" {"y" "z"}}))))

(t/deftest test-dumps-sort-keys
  (t/is (= "{\"a\": 1, \"b\": 2}" (json-m/dumps {"b" 2 "a" 1} :sort-keys true))))

(t/deftest test-dumps-separators
  (t/is (= "{\"a\":1,\"b\":2}" (json-m/dumps {"a" 1 "b" 2} :separators ["," ":"] :sort-keys true))))

(t/deftest test-dumps-string-escape
  (t/is (= "\"hello\\nworld\"" (json-m/dumps "hello\nworld")))
  (t/is (= "\"tab\\there\"" (json-m/dumps "tab\there")))
  (t/is (= "\"quote\\\"inside\"" (json-m/dumps "quote\"inside"))))

(t/deftest test-loads-primitives
  (t/is (nil? (json-m/loads "null")))
  (t/is (= true (json-m/loads "true")))
  (t/is (= false (json-m/loads "false")))
  (t/is (= 42 (json-m/loads "42")))
  (t/is (= 3.14 (json-m/loads "3.14")))
  (t/is (= "hello" (json-m/loads "\"hello\""))))

(t/deftest test-loads-list
  (t/is (= [1 2 3] (json-m/loads "[1, 2, 3]")))
  (t/is (= [] (json-m/loads "[]"))))

(t/deftest test-loads-map
  (let [result (json-m/loads "{\"a\": 1, \"b\": 2}")]
    (t/is (= 1 (get result "a")))
    (t/is (= 2 (get result "b")))))

(t/deftest test-loads-nested
  (let [result (json-m/loads "{\"x\": {\"y\": \"z\"}}")]
    (t/is (= "z" (get-in result ["x" "y"])))))

(t/deftest test-loads-mixed-types
  (let [result (json-m/loads "[true, false, null, 1, 2.5, \"hello\"]")]
    (t/is (= true (nth result 0)))
    (t/is (= false (nth result 1)))
    (t/is (nil? (nth result 2)))
    (t/is (= 1 (nth result 3)))
    (t/is (= 2.5 (nth result 4)))
    (t/is (= "hello" (nth result 5)))))

(t/deftest test-loads-string-escape
  (t/is (= "hello\nworld" (json-m/loads "\"hello\\nworld\"")))
  (t/is (= "quote\"inside" (json-m/loads "\"quote\\\"inside\""))))

(t/deftest test-loads-unicode-escape
  (t/is (= "\u0041" (json-m/loads "\"\\u0041\""))))

(t/deftest test-loads-error-invalid
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "{invalid}"))))

(t/deftest test-roundtrip
  (let [data {"name" "Alice" "age" 30 "scores" [95.5 87.0 92.3] "active" true "note" nil}]
    (t/is (= data (json-m/loads (json-m/dumps data))))))

(t/deftest test-dumps-indent
  (let [result (json-m/dumps {"a" 1 "b" [1 2]} :indent 2 :sort-keys true)]
    (t/is (clojure.string/includes? result "\n"))
    (t/is (clojure.string/includes? result "  "))))

(t/deftest test-dumps-keywords
  (t/is (= "{\"a\": 1}" (json-m/dumps {:a 1}))))

(t/deftest test-loads-whitespace
  (t/is (= {"a" 1} (json-m/loads "  {  \"a\"  :  1  }  "))))

(t/deftest test-loads-empty-string-key
  (t/is (= {"" "value"} (json-m/loads "{\"\" : \"value\"}"))))

(t/deftest test-loads-negative-number
  (t/is (= -42 (json-m/loads "-42")))
  (t/is (= -3.14 (json-m/loads "-3.14"))))

(t/deftest test-loads-scientific-notation
  (let [v (json-m/loads "1e3")]
    (t/is (< (Math/abs (- v 1000.0)) 0.001))))

(t/deftest test-dumps-large-int
  (t/is (= "9007199254740992" (json-m/dumps 9007199254740992))))

(t/deftest test-dumps-sort-keys
  (t/is (= "{\"a\": 1, \"b\": 2, \"c\": 3}" (json-m/dumps {"c" 3 "b" 2 "a" 1} :sort-keys true))))

(t/deftest test-dumps-indent
  (let [result (json-m/dumps {"a" 1} :indent 2)]
    (t/is (clojure.string/includes? result "\n"))
    (t/is (clojure.string/includes? result "  "))))

(t/deftest test-loads-unicode-escape
  (t/is (= "\u0041" (json-m/loads "\"\\u0041\"")))
  (t/is (= "A" (json-m/loads "\"\\u0041\""))))

(t/deftest test-dumps-special-chars
  (t/is (= "\"hello\\nworld\"" (json-m/dumps "hello\nworld")))
  (t/is (= "\"tab\\there\"" (json-m/dumps "tab\there"))))

(t/deftest test-dump-and-load-streams
  (let [data {"key" [1 2 3] "val" true}
        out (java.io.StringWriter.)]
    (json-m/dump data out)
    (let [s (.toString out)
          in (java.io.StringReader. s)
          result (json-m/load in)]
      (t/is (= {"key" [1 2 3] "val" true} result)))))

(t/deftest test-loads-bytes-input
  (t/is (= 42 (json-m/loads (.getBytes "42" "UTF-8"))))
  (t/is (= [1 2 3] (json-m/loads (.getBytes "[1, 2, 3]" "UTF-8"))))
  (t/is (= {"a" 1} (json-m/loads (.getBytes "{\"a\": 1}" "UTF-8")))))

(t/deftest test-loads-trailing-comma-errors
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "[1,]")))
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "{\"a\": 1,}")))
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "{")))
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "["))))

(t/deftest test-loads-invalid-literal
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "undefined")))
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads "nil")))
  (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads ""))))

(t/deftest test-dumps-ensure-ascii-default
  ;; By default, non-ASCII chars should be escaped in JSON output
  (let [result (json-m/dumps "\u00e9")]
    (t/is (or (= "\"\\u00e9\"" result) (= "\"\u00e9\"" result)))))

(t/deftest test-loads-nested-deeply
  (let [data {"a" {"b" {"c" [1 2 {"d" true}]}}}]
    (t/is (= data (json-m/loads (json-m/dumps data))))))

(t/deftest test-dumps-array-of-mixed-types
  (let [data [1 "two" true nil 3.14]]
    (t/is (= data (json-m/loads (json-m/dumps data))))))

(t/deftest test-loads-number-types
  ;; integers stay integers, floats stay floats
  (t/is (= 42 (json-m/loads "42")))
  (t/is (= 3.14 (json-m/loads "3.14")))
  (t/is (integer? (json-m/loads "42")))
  (t/is (float? (json-m/loads "3.14"))))

(t/deftest test-dumps-null
  (t/is (= "null" (json-m/dumps nil))))

(t/deftest test-dumps-booleans
  (t/is (= "true" (json-m/dumps true)))
  (t/is (= "false" (json-m/dumps false))))

(t/deftest test-roundtrip-empty-collections
  (t/is (= {} (json-m/loads (json-m/dumps {}))))
  (t/is (= [] (json-m/loads (json-m/dumps [])))))

(t/deftest test-dumps-python-float-repr
  (t/are [expected value] (= expected (json-m/dumps value))
    "1e-05"                   1e-5
    "1.5e-07"                 1.5e-7
    "0.0001"                  0.0001
    "1e+20"                   1e20
    "1e+16"                   1e16
    "123456789012345.0"       123456789012345.0
    "0.0"                     0.0
    "-0.0"                    -0.0
    "5e-324"                  Double/MIN_VALUE
    "1.7976931348623157e+308" Double/MAX_VALUE
    "[NaN, Infinity, -Infinity]" [##NaN ##Inf ##-Inf])
  (doseq [v [1e-5 -2.5e-300 1e16 Double/MIN_VALUE Double/MAX_VALUE]]
    (t/is (= v (json-m/loads (json-m/dumps v))))))

(t/deftest test-dumps-string-ascii-policy
  (let [s "\u00e9\ud83d\ude00\b\f\u007f\u0000"]
    (t/is (= "\"\\u00e9\\ud83d\\ude00\\b\\f\\u007f\\u0000\"" (json-m/dumps s)))
    (t/is (= "\"\u00e9\ud83d\ude00\\b\\f\u007f\\u0000\"" (json-m/dumps s :ensure-ascii false)))
    (t/is (= s (json-m/loads (json-m/dumps s))))))

(t/deftest test-dumps-scalar-keys
  (t/are [expected value] (= expected (json-m/dumps value))
    "{\"1\": 2}"     {1 2}
    "{\"null\": 2}"  {nil 2}
    "{\"true\": 2}"  {true 2}
    "{\"false\": 2}" {false 2}
    "{\"1e-05\": 2}" {1e-5 2})
  (t/is (= "{\"2\": 0, \"10\": 0}" (json-m/dumps {10 0 2 0} :sort-keys true)))
  (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"keys must be"
                          (json-m/dumps {[1 2] 1}))))

(t/deftest test-dumps-unserializable-values
  (doseq [v [#{1 2} :k (Object.) [1 #{2}] {"a" :k}]]
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"not JSON serializable"
                            (json-m/dumps v)))))

(t/deftest test-dumps-indent-layout
  (t/is (= "[\n  1,\n  [\n    2,\n    {}\n  ],\n  {\n    \"a\": [\n      2\n    ]\n  }\n]"
           (json-m/dumps [1 [2 {}] {"a" [2]}] :indent 2)))
  (t/is (= "[\n    1,\n    {\n        \"a\": [\n            2\n        ]\n    }\n]"
           (json-m/dumps [1 {"a" [2]}] :indent 4)))
  (t/is (= "[\n1,\n[\n2\n]\n]" (json-m/dumps [1 [2]] :indent 0)))
  (t/is (= "[\n\t1,\n\t[\n\t\t2\n\t]\n]" (json-m/dumps [1 [2]] :indent "\t")))
  (t/is (= "{\n  \"a\"=[\n    1;\n    2\n  ]\n}"
           (json-m/dumps {"a" [1 2]} :indent 2 :separators [";" "="]))))

(t/deftest test-dumps-lazy-and-empty-sequences
  (t/is (= "[1, 2, 3]" (json-m/dumps (map inc (range 3)))))
  (t/is (= "[]" (json-m/dumps (filter neg? (range 3)))))
  (t/is (= "[]" (json-m/dumps () :indent 2)))
  (t/is (= "{}" (json-m/dumps {} :indent 2))))

(t/deftest test-loads-number-grammar
  (t/is (= 123456789012345678901N (json-m/loads "123456789012345678901")))
  (t/is (= [1500.0 0 ##Inf] (json-m/loads "[1.5E+3, -0, 1e400]")))
  (let [[a b c] (json-m/loads "[NaN, Infinity, -Infinity]")]
    (t/is (Double/isNaN a))
    (t/is (= [##Inf ##-Inf] [b c])))
  (doseq [s ["01" "-" "-01" "1." "1.e3" "1-2" "\u0661"]]
    (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads s)) s)))

(t/deftest test-loads-rejects-malformed-strings-and-keys
  (doseq [s ["{a\":1}" "{1: 2}" "\"\\x\"" "\"a\nb\"" "\"\\u+123\"" "\"\\u12\"" "\"\\" "\u20031"]]
    (t/is (thrown? clojure.lang.ExceptionInfo (json-m/loads s)) (pr-str s))))
