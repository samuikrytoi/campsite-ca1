package test;

import models.MyList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MyListTest {

    private MyList<String> list;

    @BeforeEach
    public void setUp() {
        list = new MyList<>();
    }

    @Test
    public void testNewListIsEmpty() {
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertNull(list.get(0));
    }

    @Test
    public void testAddAndGetElements() {
        list.add("A");
        list.add("B");
        list.add("C");

        assertFalse(list.isEmpty());
        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    public void testGetOutOfBoundsReturnsNull() {
        list.add("OnlyOne");
        assertNull(list.get(-1));
        assertNull(list.get(1));
        assertNull(list.get(100));
    }

    @Test
    public void testRemoveHeadElement() {
        list.add("First");
        list.add("Second");
        list.add("Third");

        assertTrue(list.remove("First"));
        assertEquals(2, list.size());
        assertEquals("Second", list.get(0));
        assertEquals("Third", list.get(1));
    }

    @Test
    public void testRemoveMiddleElement() {
        list.add("First");
        list.add("Second");
        list.add("Third");

        assertTrue(list.remove("Second"));
        assertEquals(2, list.size());
        assertEquals("First", list.get(0));
        assertEquals("Third", list.get(1));
    }

    @Test
    public void testRemoveTailElement() {
        list.add("First");
        list.add("Second");
        list.add("Third");

        assertTrue(list.remove("Third"));
        assertEquals(2, list.size());
        assertEquals("Second", list.get(1));
        assertNull(list.get(2));
    }

    @Test
    public void testRemoveNonExistentAndNull() {
        list.add("A");
        assertFalse(list.remove("Z"));
        assertFalse(list.remove(null));
        assertEquals(1, list.size());
    }

    @Test
    public void testRemoveFromEmptyList() {
        assertFalse(list.remove("Anything"));
        assertEquals(0, list.size());
    }

    @Test
    public void testContains() {
        list.add("WiFi");
        list.add("Pool");

        assertTrue(list.contains("WiFi"));
        assertTrue(list.contains("Pool"));
        assertFalse(list.contains("Spa"));
    }

    @Test
    public void testClearList() {
        list.add("One");
        list.add("Two");
        list.clear();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertNull(list.get(0));
    }
}