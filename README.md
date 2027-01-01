# ToDo List

A command line program in Java for managing daily tasks. Each user has private lists and tasks.

## Requirements

- Windows with PowerShell.
- JDK 17. The commands `java` and `javac` must be on the `PATH`.

Nothing else has to be installed. The test library is in the `lib` folder.

## Run the program

Get the project and open its folder.

```powershell
git clone https://github.com/setayeshbastami/todo-list-cli.git
cd todo-list-cli
```

Compile the program.

```powershell
javac -encoding UTF-8 -d out/main (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
```

Set the terminal to UTF-8. The program messages are in Persian and without this setting Persian text is not read or shown correctly. It is needed once in each new terminal window.

```powershell
chcp 65001
```

Start the program.

```powershell
java -cp out/main ir.aut.todolist.Main
```

The program shows a numbered menu. Enter `0` to exit. The data is kept only in memory and is lost when the program ends.

## Run the tests

Compile the program first and then compile the tests.

```powershell
javac -encoding UTF-8 -cp "out/main;lib/junit-platform-console-standalone-1.11.4.jar" -d out/test (Get-ChildItem src/test/java -Recurse -Filter *.java).FullName
```

Run all tests.

```powershell
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path "out/main;out/test;src/test/resources" --scan-class-path out/test
```

The last lines of the output show how many tests passed and failed. All 114 tests must pass.

## Project structure

```text
src/main/java/ir/aut/todolist
    Main and TodoApplication   start the program and connect its parts
    cli                        menus and input and output
    service                    the work of each user story
    service/repository         interfaces for data access
    storage                    in memory versions of the repositories
    model                      domain objects and their rules
src/test/java/ir/aut/todolist
    story                      tests of the 12 user stories from input to output
    repository                 contract tests of the repositories
    service and cli            tests of the services and the menu
lib                            JUnit for running the tests
docs
    domain-stories             domain stories and their images
    domain-model               domain model
    uml                        UML diagrams and their images
    behavior                   program outputs before and after the redesign
    layer-responsibilities.md  work of each layer in each user story
Report.pdf                     project report in Persian
```

The diagram sources end with `.drawio` or `.puml` and each one has a `.png` image next to it. The outputs of the two versions are compared in [comparison.md](docs/behavior/comparison.md).

## Repository contracts

The services reach data only through three interfaces in `ir.aut.todolist.service.repository`. The startup part gives them the in memory versions from `ir.aut.todolist.storage`.

These rules hold for every method.

- An input is never `null`.
- A missing item is a normal result. A search returns an empty `Optional` or an empty `List` and never `null`.
- If the storage cannot be read or changed the method throws `DataAccessException`. The caller can then tell a failure from an empty result.
- A repository does not check ownership or unique names. The services do that.

### `UserRepository`

| Method | Input | Result | Error |
|---|---|---|---|
| `Long nextId()` | Nothing | A new user id. The same id is never given twice. | `DataAccessException` |
| `void save(User user)` | A user with an id from `nextId` | The user is stored. A stored user with the same id is replaced. | `DataAccessException` |
| `Optional<User> findByUsername(Username username)` | The exact username. Letter case matters. | The user with this username. Empty if no user has it. | `DataAccessException` |

### `TaskListRepository`

| Method | Input | Result | Error |
|---|---|---|---|
| `Long nextId()` | Nothing | A new list id. The same id is never given twice and the id of a deleted list is not used again. | `DataAccessException` |
| `void save(TaskList list)` | A list with an id from `nextId` | The list is stored. A stored list with the same id is replaced. | `DataAccessException` |
| `Optional<TaskList> findById(Long id)` | A list id | The list with this id for any owner. Empty if it does not exist. | `DataAccessException` |
| `List<TaskList> findByOwner(Long ownerId)` | A user id | All lists of this user in ascending order of id. Empty if the user has no list. | `DataAccessException` |
| `void delete(Long id)` | A list id | The list is removed and other lists stay. Nothing changes if the id does not exist. The tasks are not touched so the caller deletes only an empty list. | `DataAccessException` |

### `TaskRepository`

| Method | Input | Result | Error |
|---|---|---|---|
| `Long nextId()` | Nothing | A new task id. The same id is never given twice and the id of a deleted task is not used again. | `DataAccessException` |
| `void save(Task task)` | A new task with an id from `nextId` or a changed task | The task is stored with its current values. A stored task with the same id is replaced. A change is guaranteed to stay only after `save`. | `DataAccessException` |
| `Optional<Task> findById(Long id)` | A task id | The task with this id in any list. Empty if it does not exist. | `DataAccessException` |
| `List<Task> findByList(Long listId)` | A list id | All tasks of this list in ascending order of id. Empty if the list has no task or does not exist. | `DataAccessException` |
| `void delete(Long id)` | A task id | The task is removed and other tasks stay. Nothing changes if the id does not exist. | `DataAccessException` |

The contract tests in `src/test/java/ir/aut/todolist/repository` check these rules on the in memory versions. A new version of a repository can run the same tests.
