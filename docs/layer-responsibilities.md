# Responsibility of each layer

The command line reads the input and shows the result. The service applies the rules of the story. The repository only stores and finds data.

These points are the same in many stories.

- The command line changes the text of an id or a priority or a status or a date to a value and rejects a wrong form before the value reaches the service.
- The command line shows a Persian message when a service rejects an operation or when access to data fails.
- In stories 3 to 12 the service first checks that a user is logged in. The command line also stops a guest before asking for any input.
- The service checks the owner of a list or a task. It gives the same answer for a missing item and an item of another user.

| Story | Command line | Service | Repository |
|---|---|---|---|
| 1. Register | `AccountCli` asks for the username and the password and shows the result. | `UserService` checks that both are given and the username is free and the password is long enough. It hashes the password and the user stays a guest. | `UserRepository` finds a user by username and gives a new id and stores the user. |
| 2. Log in | `AccountCli` asks for the username and the password and shows the result. | `UserService` checks the password and opens the session. It gives one answer for a wrong username and a wrong password. | `UserRepository` finds the user by username. |
| 3. Log out | `AccountCli` starts the logout and shows the result. The menu then shows only the guest options. | `UserService` closes the session. | No repository is used. |
| 4. Create a list | `ListCli` asks for the name and shows the result. | `ListService` checks the length of the name and that the user has no other list with it. | `TaskListRepository` finds the lists of the user and gives a new id and stores the list. |
| 5. View lists | `ListCli` shows the id and the name and the number of remaining tasks of each list or says that there is no list. | `ListService` takes only the lists of the user and counts the tasks that are not done. | `TaskListRepository` finds the lists of the user. `TaskRepository` finds the tasks of each list. |
| 6. Delete a list | `ListCli` asks for the list id and shows the result. | `ListService` checks the owner and rejects a list that has any task. | `TaskListRepository` finds and deletes the list. `TaskRepository` finds the tasks of the list. |
| 7. Add a task | `TaskCli` asks for the list id and the title and the priority and the deadline and shows the result. | `TaskService` checks the owner of the list and the title and that the deadline is not in the past. The new task is not done. | `TaskListRepository` finds the list. `TaskRepository` gives a new id and stores the task. |
| 8. View the tasks of a list | `TaskCli` asks for the list id and shows all values of each task or says that the list has no task. | `TaskService` checks the owner of the list. | `TaskListRepository` finds the list. `TaskRepository` finds the tasks of the list. |
| 9. Edit a task | `TaskCli` asks for the task id and the new values. An empty answer keeps the old value. | `TaskService` checks the owner and rejects a done task. It checks all new values before changing anything and keeps an old deadline that was not touched. | `TaskRepository` finds the task and stores the changed task. `TaskListRepository` finds the list of the task. |
| 10. Change the status | `TaskCli` asks for the task id and the new status and shows the result. | `TaskService` checks the owner and rejects the status that the task already has. | `TaskRepository` finds the task and stores the changed task. `TaskListRepository` finds the list of the task. |
| 11. Delete a task | `TaskCli` asks for the task id and shows the task and asks for confirmation. If the user cancels nothing is deleted. | `TaskService` checks the owner and deletes the task in any status. | `TaskRepository` finds and deletes the task. `TaskListRepository` finds the list of the task. |
| 12. View overdue tasks | `TaskCli` shows each task with the name of its list or says that there is no overdue task. | `TaskService` takes the tasks of all lists of the user that are not done and have a deadline before today. It sorts them by deadline and then by id. | `TaskListRepository` finds the lists of the user. `TaskRepository` finds the tasks of each list. |
