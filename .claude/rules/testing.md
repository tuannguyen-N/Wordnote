---
paths:
  - "app/src/test/**"
  - "app/src/androidTest/**"
---

# Tests

- Start the test name with the rule code when there is one: `br01_sameWordDifferentCase_opensExisting`.
- Check behaviour visible from the outside, not how many times an internal function was called.
- Use hand-written fakes for repositories instead of mocks.
- Pass in the time and the random source. No `Thread.sleep`, and no dependence on the date the test runs.
- Every bug fix comes with a test that failed before the fix.
- Delete `ExampleUnitTest` and `ExampleInstrumentedTest` once real tests replace them.
