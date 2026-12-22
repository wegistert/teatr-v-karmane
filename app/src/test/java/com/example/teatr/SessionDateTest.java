package com.example.teatr;

import org.junit.Test;

import static org.junit.Assert.*;

public class SessionDateTest {
    @Test
    public void formatsCalendarDatesInRussian() {
        assertEquals("3 февраля 2027", SessionDate.display("2027-02-03"));
        assertEquals("Дата уточняется", SessionDate.display(null));
        assertEquals("2027-02-30", SessionDate.display("2027-02-30"));
    }
}
