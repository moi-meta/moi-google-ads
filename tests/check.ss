(import (chezscheme) (moi test) (prefix (moi json) json:) (prefix (moi-google-ads) provider/))

(test "moi-google-ads provider commands"
  (expect (provider/banner 'sample "unit" #f))
  (expect (provider/dock 'sample "unit" (provider/retry 2)))
  (expect (provider/dock 'sample "unit" (provider/privacy 1)))
  (expect-raises condition? (provider/banner 'ad "" #f))
  (expect-raises condition? (provider/retry 0))
  (expect-raises condition? (provider/dock 'ad "unit" 'retry)))

(test "moi-google-ads direct SDKs and reviewed classpaths"
  ;; The app resolves the transitive graph. Check the manifest and any
  ;; supplied release locks without assuming particular indirect versions.
  (define spec (json:parse (call-with-input-file "moi-package.json" get-string-all)))
  (define android (json:ref (json:ref spec "native") "android"))
  (expect (not (json:ref android "constraints")))
  (for-each
    (lambda (path)
      (define lock (json:parse (call-with-input-file path get-string-all)))
      (expect (zero? (vector-length (json:ref lock "constraints"))))
      (for-each (lambda (cp)
                  (let ([graph (json:ref (json:ref lock cp) "graph")])
                    (vector-for-each (lambda (pin) (expect (json:ref graph pin)))
                                     (json:ref android "maven"))))
                '("releaseCompileClasspath" "releaseRuntimeClasspath")))
    (command-line-arguments)))
