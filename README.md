<p align="center"><img src="docs/assets/banner.png" alt="clojure-battery: Python standard library modules, rewritten in Clojure" width="880"></p>

<p align="center"><strong>Python standard library modules, rewritten in Clojure</strong></p>

<p align="center"><a href="https://github.com/conao3/clojure-battery/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-battery?style=flat" alt="GitHub stars"></a></p>

<h1>clojure-battery</h1>

Clojure ports of modules from Python's standard library. The name comes from Python's "batteries included" philosophy.

## Examples

### Iterator helpers

```clojure
(require '[conao3.battery.itertools :as it])

(vec (it/sliding-window [1 2 3 4] 3))
;; => [[1 2 3] [2 3 4]]

(vec (it/batched [1 2 3 4] 2 :strict true))
;; => [[1 2] [3 4]]

(vec (take 3 (it/islice (range) 2 nil 3)))
;; => [2 5 8]
```

Windows overlap by all but one item, and incomplete windows are omitted. Batches
do not overlap. By default, a short final batch is returned; add
`:strict true` to throw when that batch is reached. `islice` uses non-negative
indices, an exclusive stop, and a positive step. A nil stop lets the slice
continue until the input runs out.

### Binary search and Unicode

```clojure
(require '[conao3.battery.bisect :as bisect]
         '[conao3.battery.builtins :as builtins])

(bisect/bisect-left [{:rank 1} {:rank 3} {:rank 3}] 3 :key :rank)
;; => 1

(builtins/len (str "a" (builtins/chr 0x1f600)))
;; => 2
```

For keyed searches, pass the key itself as the search value. For `insort-left`
and `insort-right`, pass the original value and an atom holding the sorted
sequence. The key function is used for comparison, but the original value is
inserted. Use a pure key function because an atom update can be retried.

`len` counts Unicode code points in strings, not UTF-16 code units or grapheme
clusters. `chr` returns a JVM character for a basic multilingual plane (BMP)
code point and a string for a supplementary code point. `ord` accepts either
representation.
