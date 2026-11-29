(ns clojure+.test-run-test
  (:require
   [clojure.test :as test :refer [deftest is]]
   [clojure+.test :as test+]))

(defn- create-test-ns [ns-sym log test-names]
  (let [ns (create-ns ns-sym)]
    (doseq [t test-names]
      (intern ns
        (with-meta t {:test #(swap! log conj [ns-sym t])})
        nil))
    ns))

(deftest run-not-randomized-test
  ;; https://github.com/tonsky/clojure-plus/issues/32
  (let [log (atom [])]
    (try
      (create-test-ns 'test-run-test-b log '[b2 b1])
      (create-test-ns 'test-run-test-a log '[a2 a1])
      (let [res (with-out-str
                  (binding [test/*test-out* *out*]
                    (test+/run {:randomize? false}
                      'test-run-test-b
                      'test-run-test-a)))]
        (is (= '[[test-run-test-a a1]
                 [test-run-test-a a2]
                 [test-run-test-b b1]
                 [test-run-test-b b2]]
              @log)
          res))
      (finally
        (remove-ns 'test-run-test-a)
        (remove-ns 'test-run-test-b)))))
