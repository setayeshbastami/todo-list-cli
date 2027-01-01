# Behavior before and after the redesign

The same tests run both versions through their input and output. The initial version is the tag `v1.0.0`. The tests of the stories did not change after this tag. Each test saves everything that the program asked and showed.

| Story | What the scenarios cover | Scenarios | Passed before | Passed after | Different outputs |
|---|---|---|---|---|---|
| 1. Register | Success. Taken username. Missing username or password. Password length. | 9 | 9 | 9 | 0 |
| 2. Log in | Success. Wrong username or password. Missing username. Spaces in the password. | 7 | 7 | 7 | 0 |
| 3. Log out | Success. Login needed again for stories 4 to 12. Data stays. | 2 | 2 | 2 | 0 |
| 4. Create a list | Success. Name length. Repeated name. Same name for another user. | 6 | 6 | 6 | 0 |
| 5. View lists | Number of remaining tasks. No lists. Lists of other users. | 3 | 3 | 3 | 0 |
| 6. Delete a list | Success. List with a done or not done task. Missing list or list of another user. | 7 | 7 | 7 | 0 |
| 7. Add a task | Success. Title and priority and deadline and date errors. Missing list or list of another user. | 11 | 11 | 11 | 0 |
| 8. View the tasks of a list | All values. Empty list. Missing list or list of another user. | 5 | 5 | 5 | 0 |
| 9. Edit a task | Success. Done task. Nothing saved after an error. Untouched old deadline. Missing task or task of another user. | 12 | 12 | 12 | 0 |
| 10. Change the status | Both directions. Same status. Missing task or task of another user. | 6 | 6 | 6 | 0 |
| 11. Delete a task | Confirm and cancel. Done task. Missing task or task of another user. | 8 | 8 | 8 | 0 |
| 12. View overdue tasks | Order by deadline and id. Done tasks. Tasks without a deadline. Tasks of other users. | 4 | 4 | 4 | 0 |
| Wrong input in the menu | Unknown option. Very large id. End of input. | 5 | 5 | 5 | 0 |
| All | | 85 | 85 | 85 | 0 |

The full texts are in `initial/transcripts` and `redesigned/transcripts`. This command shows no difference between them.

```
git diff --no-index docs/behavior/initial/transcripts docs/behavior/redesigned/transcripts
```

The redesigned version has one new message for a failed access to data. The storage in memory never fails so no scenario reaches it. The test `MainMenuCliTest` checks it with a broken repository.
