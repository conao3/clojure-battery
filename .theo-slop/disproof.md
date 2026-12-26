# Stage 2 independent disproof

Reviewed `e612f128c5c72c23940809bdf307cc8a9726f9d7`. Of 1,421 findings, **35 survived, 1,317 were disproved and 69 received public API vetoes**. No finding targeted a child sleeping for cancellation, timeout or termination. Keep all sleeps and the isolated JSON load.

Verdicts address the proposed change. A real defect can still fail the preservation requirement. Only the actions specified in `disproof.json` survived.

## Safe scope for Stage 3

| S1 IDs | Action |
| --- | --- |
| 0017 | Compare gettext's two expected paths with the actual `find` result. The existing comparison builds the same strings twice. |
| 0018-0023 | Delete the six unreferenced private definitions only. Preserve the plural validator and active wrapping, decoding and assertion paths. |
| 0029, 0032-0036, 0038-0042 | Remove eleven unused binding pairs. Keep live callback atoms, inline scheduler rows, queue joins and semaphore calls. |
| 0090, 0092-0093, 0095, 0101-0103, 0108 | Merge distinct checks into the final test under its existing name. Preserve both sets of inputs. |
| 0091, 0100, 0104-0106, 0109-0110, 0112-0113 | Drop only earlier overwritten definitions whose checks remain covered. |

All 25 earlier bodies passed when evaluated separately. Runtime Var metadata confirmed every later binding. Four pairs were identical and five earlier bodies were otherwise covered. In particular, **keep S1-0164**. Its purported duplicate at sys_test.clj L53 was overwritten at L104. L143 still checks every path element.

## Parser compatibility

Both public `test-dispatch` Vars take `[test-id]`. The default classpath contains only `src`. A thin shim would need the full implementation available there, including all accepted IDs, side effects, assertions and unknown-ID exceptions. Moving the implementation exclusively into tests breaks ordinary consumers. Keep both dispatchers in place.

The JVM returned all 1,513 argparse and 153 optparse IDs, including 61 unwrapped argparse cases. Instrumenting `parse-known-args` confirmed the ordered arguments for all 901 repeated batches and zero parses for 126 empty batches. Removing a wrapper loses a distinct routing check and a selectable test name. Even the 167 identity wrappers detect missing labels. CI runs the full suite via Make and Kaocha. No repository filter or parser fixture makes those names interchangeable.

At argparse.clj L4145-4150 the empty string succeeds. L3731-3733 supplies an explicit destination. Both routes returned their ID even when a temporary JVM redefinition forced `add-argument` to throw. Neither tests `threw?`. Enforcing rejection would break today's calls. Separately, an explicit false default returned nil. Specify these contracts before changing public behavior.

## Verification limits

Used the three checksum-verified baseline jars and Clojure 1.12.0. Compared all 1,165 public names with runtime exports, checked inventory locations and compared test forms. The calendar regex at L310 matches L40 in text despite distinct Java Pattern objects. Random bisect draws and gettext fixture runs can differ across otherwise matching bodies.

Checked repository references, including private Var access, namespace lookups, macro uses, test configuration and CI. No downstream use of the six private helpers appeared in the checkout. External reflective consumers cannot be ruled out. The ten baseline runs have no paired alternative. These targeted probes establish no speedup and do not constitute a fresh full-suite run.
