# Android emulator captures

The four PNG files show the running maintained app on a Pixel 7-profile Android API 35 emulator in GitHub Actions. The instrumented test invokes Android screencap through UiAutomation and decodes each PNG before the workflow pulls it from its shell-owned fixture directory. The images are committed without edits.

The account alex.river and all displayed events are fictional test fixtures. The app starts with an empty database and lets its user create an account. The editor capture shows an unsaved example. The calendar capture follows the selected-event scroll check and shows a scrolled viewport with its header above the visible area. It selects May 16, 2031; the UI test checks the selected date, its matching event, and complete visibility of its day cell and header.

The provenance JSON identifies the tested source commit, workflow run, artifact, and individual image hashes and dimensions. Committed images document that identified run; subsequent CI runs retain fresh captures in their validation artifacts.

Use a disposable emulator for instrumented checks. The tests reset this app's local database and create only their own fixture records and capture files.
