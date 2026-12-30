# Original source audit

Audited original main: `4109edac552781a513f8740670af7df7848daab0`. The source was packaged as `ET_FINAL.zip`, containing 674 files. The archive and original README remain unchanged.

| Original finding | Consequence in the app | Maintained correction |
|---|---|---|
| Home/calendar/edit navigation was available before authentication | Signing in did not protect event access | One activity renders protected screens only with an authenticated in-memory session |
| Passwords stored in the Users table as text | The local database held the original password values | Salted PBKDF2-HMAC-SHA256 through established platform APIs; no plaintext password column |
| Events had no user-owner column | All accounts shared the same event records | Required user foreign key and owner predicates on reads/edits/deletes |
| Blank quick-add inserted before checking the title | Invalid empty rows could be created even when the UI reported failure | Validate a complete title/date/notes draft before writing |
| Edits matched the original event name | Multiple same-name events could be changed together | Stable integer event ID plus account ownership |
| Update checked for -1 instead of affected-row count | A missing event could be reported as successfully updated | Exactly one affected row is required |
| Delete was listed as a requirement but not implemented | Users could not complete the advertised CRUD workflow | Confirmed deletion of one owned event |
| EditFormActivity only inflated a layout | Tapping an event did not bind it to a working edit form | Selected event fields and ID are loaded into the editor |
| Calendar was a static month display plus selection toast | Saved events did not appear on the calendar | Per-day counts and selected-day event cards |
| Sunday labels combined with an unnormalized Monday-based weekday offset | Months beginning on Sunday were shifted by a full week | Consistent Monday-first headers/cells with broad calendar regression tests |
| Cursors were not consistently closed and work ran on the UI thread | Resources could accumulate and expensive work could interrupt interaction | Try-with-resources and a serial background worker |
| Upgrade handler dropped tables without rebuilding/migrating them | A schema upgrade could remove data and leave missing tables | Separate maintained app identity/database; unsupported future upgrades fail without dropping records |
| Date/details fields used password input types in the unfinished form | Ordinary event fields were obscured | Native date picker and ordinary multiline notes |
| Fixed legacy build tooling and generated output only inside a ZIP | The active code and verification process were hard to inspect | Browsable maintained source, checksum-pinned wrapper, CI and actual emulator evidence |

There was no SMS implementation or declared SMS permission in the supplied main manifest. This audit does not invent that feature or count it as completed. No original on-device database or historical runtime results were provided. The maintained app is a later repair, not a claim that the original APK was reproduced and passed these checks.
