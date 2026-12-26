# Stage 1 audit of clojure-battery

Base `674ae835fc681269a065828998adc7fb0d33c17e`. The largest consolidation candidate is 901 argparse tests that repeat the same parser checks. The highest priority coverage issue is 25 test Vars defined twice. Of these, 21 have different bodies. Preserve their distinct assertions.

## Baseline

All ten sequential fresh JVM runs passed 3,568 tests each with zero failures and errors. Wall time including load ranged from 25.504563091 to 38.480522221 seconds. Median was 30.106577015 seconds. Assertions varied from 26,317 to 26,325. For example, bisect tests at 249-289 conditionally assert at randomly chosen insertion boundaries. No pass/fail flake was observed. Concurrent audit work makes small timing differences unreliable.

The Cloud VM has OpenJDK 21 and lacks the Clojure CLI. The runner uses Clojure 1.12.0 jars from Maven Central and clojure.test directly. All 65 test namespaces match tests.edn and none use the skip marker. Kaocha ordering and plugins are outside this measurement. baseline.json includes the runner, dependency hashes, individual timings and a separate profile. The slowest profiled test, json/test-cold-load, took 3.298750381 seconds and checks an isolated JVM require. Preserve that isolation. No sleep is a removal candidate.

Only the baseline implementation exists in this audit. After time, ABAB comparison and speedup are unmeasured. Win size estimates describe code volume.

| Candidate | Evidence | Win size | Risk |
| --- | --- | --- | --- |
| Repeated argparse batches | 901 wrappers, 1,802 test lines | High | Med |
| Identity dispatch | 167 wrappers, 366 test lines | Med | Low |
| Empty failure lists | 126 wrappers, 252 test lines | Med | Med |
| Private helpers without callers | 6 helpers, 79 lines | Low | Low |
| Relocating embedded dispatch | 5,062 source lines including two public entry points | High | High |

## Parser coverage

The argparse region at 517-4185 spans 3,669 lines inclusive, with supporting helpers at 498-515. Optparse at 1154-2546 spans 1,393. Both export test-dispatch. Removing a public entry point or changing the accepted IDs changes observable behavior. The API snapshot includes both.

| Wrapper behavior | argparse | optparse |
| --- | ---: | ---: |
| Returns its ID without exercising a feature | 135 | 32 |
| Builds the parser but selects zero failure inputs | 126 | 0 |
| First wrapper per nonempty batch and selected branch | 185 | 0 |
| Additional wrappers for those batches | 901 | 0 |
| Discards the result under test | 3 | 0 |
| Other checks, including constructors and exceptions | 102 | 121 |
| Total | 1,452 | 153 |

Each repeated batch uses the same case body and success/failure selection. A separate VM probe wrapped parse-known-args, delegated to the original and recorded argument sequences for every argparse wrapper. Each repeated sequence matched its representative. Verify that fixture state and test selection do not depend on the names. At 519-542 the group and argument-source suffixes do not change setup. At 544-566 the failure list is empty. A zero parse count alone proves little because constructor tests can check errors without parsing.

Argparse has 61 further IDs without matching wrappers, including 60 batch IDs and one identity. These remain callable. Its two discarded threw? values at 3732 and 4146 mask accepted calls. The first even supplies a destination. The VM also returned nil for an explicit false default at 157-159. Optparse uses real assertions in many branches. Preserve their error and output checks when evaluating the wrappers.

## Other findings for independent review

- Test discovery sees only the final binding of each name. Check the 25 shadowed-test entries against the later source locations. Four pairs match after reading forms. The other 21 need individual coverage decisions.
- Both bisect backend labels select the same :python environment. Random draws can differ. The key-function tests at 365 and 374 use different inputs. Keep distinct vectors.
- gettext test-find-all compares reconstructed fixtures and ignores the find result. The HTML diff test expects an empty table. Access and change time both read modification time. These need behavior decisions before cleanup.
- Private helper candidates include the singular optparse validator and two old formatting paths. Check references by exact symbol, including external Var access. The plural validator has a live caller.
- Literal fractions, map membership and IFn checks can pass independently of this library. A literal true after a lock call still leaves blocking and exceptions observable.

## Reading the artifacts

The full-file mechanical review covers 34,040 lines across 65 source and 65 test files. It combines Clojure reader traversal of all 5,238 top-level forms and nested calls, line and comment scans, binding and reference checks, comparison of test bodies, runtime test discovery and targeted semantic inspection. Findings are hypotheses for independent review. Static matches cannot establish equivalence under every fixture or detect all semantic bugs.

audit.json contains 1,421 findings. Lines are one-based inclusive pairs. A nonzero lines_removable estimates candidate lines after preserving delimiters and behavior. Zero indicates a coverage issue, a compatibility constraint or insufficient evidence for deletion. Findings can overlap. is_public_var refers to the production Var containing the finding. Test declarations and private helpers are marked false.

Inventory test rows contain declaration line, test name and passing assertions in the separate profile. Null denotes an overwritten definition. Parser rows append the source case label line, classification and measured argparse parse count. Optparse counts are null. The API TSV lists every source ns-publics entry with metadata kind, declared arglists and source line. A nil line indicates missing source metadata. A nil arglist indicates missing metadata, including callable aliases. Generated record parameter names can vary by runtime.
