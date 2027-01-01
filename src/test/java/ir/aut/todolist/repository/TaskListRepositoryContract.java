package ir.aut.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todolist.model.ListName;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.service.repository.TaskListRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

abstract class TaskListRepositoryContract {
    private static final Long OWNER = 7L;
    private static final Long OTHER_OWNER = 8L;
    private static final Long UNKNOWN_ID = 303L;

    private final TaskListRepository lists = createRepository();

    abstract TaskListRepository createRepository();

    @Test
    void givesNewIdEveryTime() {
        assertNotEquals(lists.nextId(), lists.nextId());
    }

    @Test
    void findsSavedListById() {
        Long id = save(OWNER, "work");

        TaskList found = lists.findById(id).orElseThrow();

        assertEquals(id, found.getId());
        assertEquals(new ListName("work"), found.getName());
        assertTrue(found.belongsTo(OWNER));
    }

    @Test
    void returnsEmptyForUnknownId() {
        assertTrue(lists.findById(UNKNOWN_ID).isEmpty());
    }

    @Test
    void findsListsOfOneOwnerInOrderOfId() {
        Long first = lists.nextId();
        Long second = lists.nextId();
        lists.save(new TaskList(second, OWNER, new ListName("study")));
        lists.save(new TaskList(first, OWNER, new ListName("work")));
        save(OTHER_OWNER, "home");

        assertEquals(List.of(first, second), findIds(OWNER));
    }

    @Test
    void returnsEmptyListForOwnerWithoutLists() {
        save(OTHER_OWNER, "home");

        assertTrue(lists.findByOwner(OWNER).isEmpty());
    }

    @Test
    void deletesOnlyGivenList() {
        Long deleted = save(OWNER, "work");
        Long kept = save(OWNER, "study");

        lists.delete(deleted);

        assertTrue(lists.findById(deleted).isEmpty());
        assertEquals(List.of(kept), findIds(OWNER));
    }

    @Test
    void changesNothingWhenDeletedIdIsUnknown() {
        Long id = save(OWNER, "work");

        lists.delete(UNKNOWN_ID);

        assertEquals(List.of(id), findIds(OWNER));
    }

    @Test
    void neverGivesIdOfDeletedListAgain() {
        Long deleted = save(OWNER, "work");

        lists.delete(deleted);

        assertNotEquals(deleted, lists.nextId());
    }

    private Long save(Long ownerId, String name) {
        Long id = lists.nextId();
        lists.save(new TaskList(id, ownerId, new ListName(name)));
        return id;
    }

    private List<Long> findIds(Long ownerId) {
        return lists.findByOwner(ownerId).stream().map(TaskList::getId).toList();
    }
}
