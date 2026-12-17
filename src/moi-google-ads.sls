(library (moi-google-ads)
  (export banner dock retry privacy)
  (import (chezscheme)
          (prefix (moi view) view/)
          (prefix (moi json) json/))

  (define-record-type request (fields serial action token))
  (define (command serial action token)
    (unless (and (integer? serial) (exact? serial) (<= 1 serial 9007199254740991))
      (error action "expected a positive, increasing request number" serial))
    (make-request serial (symbol->string action) token))

  ;; (retry 1) returns a reload request. Increment the number on each explicit retry.
  (define (retry serial) (command serial 'retry ""))
  ;; (privacy 2) requests the UMP privacy options form from a user action.
  (define (privacy serial) (command serial 'privacy ""))

  (define (settings unit action)
    (unless (or (not action) (request? action))
      (error 'settings "expected #f or a request from moi-google-ads"))
    (for-each (lambda (value)
                (unless (and (string? value) (< 0 (string-length value) 2049))
                  (error 'settings "expected a nonempty identifier or public key")))
              (list unit))
    (json/stringify
      (json/object
        (cons "unit" unit)
        (cons "serial" (if action (request-serial action) 0))
        (cons "action" (if action (request-action action) ""))
        (cons "token" (if action (request-token action) "")))))

  ;; (banner key unit #f) returns a 320 by 50 dp inline banner. Pass (retry 1) or (privacy 2) to update it.
  (define (banner key unit action)
    (view/size 320 50 (view/native-view key "moi-google-ads" (settings unit action))))

  ;; (dock key unit #f) reserves the bottom strip only after loading. Mount once per screen.
  (define (dock key unit action)
    (view/native-dock key "moi-google-ads" (settings unit action))))
