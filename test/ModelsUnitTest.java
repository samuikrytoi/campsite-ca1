package test;

import models.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

public class ModelsUnitTest {

    // --- Guest Tests (1-6) ---

    @Test
    public void testGuestConstructorAndGetters() {
        Guest g = new Guest(10, "Alex", "2001-02-03", "Waterford", "0891112233", "alex@test.ie", "Note");
        assertEquals(10, g.getGuestId());
        assertEquals("Alex", g.getName());
        assertEquals("2001-02-03", g.getDateOfBirth());
        assertEquals("Waterford", g.getAddress());
        assertEquals("0891112233", g.getPhone());
        assertEquals("alex@test.ie", g.getEmail());
        assertEquals("Note", g.getExtraInfo());
    }

    @Test
    public void testGuestSetters() {
        Guest g = new Guest(1, "A", "2000-01-01", "Addr1", "111", "a@a.ie", "N1");
        g.setGuestId(2);
        g.setName("B");
        g.setDateOfBirth("1999-12-31");
        g.setAddress("Addr2");
        g.setPhone("222");
        g.setEmail("b@b.ie");
        g.setExtraInfo("N2");

        assertEquals(2, g.getGuestId());
        assertEquals("B", g.getName());
        assertEquals("1999-12-31", g.getDateOfBirth());
        assertEquals("Addr2", g.getAddress());
        assertEquals("222", g.getPhone());
        assertEquals("b@b.ie", g.getEmail());
        assertEquals("N2", g.getExtraInfo());
    }

    @Test
    public void testGuestToString() {
        Guest g = new Guest(5, "Maria", "1998-05-05", "Cork", "087", "maria@ie.com", "");
        String s = g.toString();
        assertTrue(s.contains("Maria"));
        assertTrue(s.contains("5"));
        assertTrue(s.contains("maria@ie.com"));
    }

    // --- Booking Tests (4-9) ---

    @Test
    public void testBookingConstructorAndGetters() {
        LocalDate s = LocalDate.of(2026, 5, 1);
        LocalDate e = LocalDate.of(2026, 5, 4);
        Booking b = new Booking("BK-50", 7, "Area-1", "P-9", s, e, 240.0);

        assertEquals("BK-50", b.getBookingId());
        assertEquals(7, b.getGuestId());
        assertEquals("Area-1", b.getCampingAreaId());
        assertEquals("P-9", b.getPlotId());
        assertEquals(s, b.getStartDate());
        assertEquals(e, b.getEndDate());
        assertEquals(240.0, b.getTotalCost(), 0.01);
    }

    @Test
    public void testBookingSetters() {
        Booking b = new Booking("BK-1", 1, "A1", "P1", LocalDate.now(), LocalDate.now().plusDays(1), 50.0);
        LocalDate newStart = LocalDate.of(2026, 8, 10);
        LocalDate newEnd = LocalDate.of(2026, 8, 15);

        b.setBookingId("BK-2");
        b.setGuestId(99);
        b.setCampingAreaId("A2");
        b.setPlotId("P2");
        b.setStartDate(newStart);
        b.setEndDate(newEnd);
        b.setTotalCost(500.0);

        assertEquals("BK-2", b.getBookingId());
        assertEquals(99, b.getGuestId());
        assertEquals("A2", b.getCampingAreaId());
        assertEquals("P2", b.getPlotId());
        assertEquals(newStart, b.getStartDate());
        assertEquals(newEnd, b.getEndDate());
        assertEquals(500.0, b.getTotalCost(), 0.01);
    }

    @Test
    public void testBookingOverlapsExactSameDates() {
        Booking b = new Booking("BK-1", 1, "A1", "P1",
                LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 15), 300.0);
        assertTrue(b.overlapsWith(LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 15)));
    }

    @Test
    public void testBookingOverlapsInsideRange() {
        Booking b = new Booking("BK-1", 1, "A1", "P1",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 20), 900.0);
        assertTrue(b.overlapsWith(LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 10)));
    }

    @Test
    public void testBookingNoOverlapBeforeAndAfter() {
        Booking b = new Booking("BK-1", 1, "A1", "P1",
                LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 15), 300.0);
        assertFalse(b.overlapsWith(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 5)));
        assertFalse(b.overlapsWith(LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 25)));
    }

    @Test
    public void testBookingToString() {
        Booking b = new Booking("BK-77", 1, "A1", "P-3",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 3), 100.0);
        String text = b.toString();
        assertTrue(text.contains("BK-77"));
        assertTrue(text.contains("P-3"));
    }

    // --- Plot Tests (10-16) ---

    @Test
    public void testPlotConstructorAndGetters() {
        Plot p = new Plot("P-10", "apartment", true, 3, 6, 65.5, 120.0, "http://img.ie/1");
        assertEquals("P-10", p.getPlotId());
        assertEquals("apartment", p.getType());
        assertTrue(p.isHasPower());
        assertEquals(3, p.getBedrooms());
        assertEquals(6, p.getBeds());
        assertEquals(65.5, p.getSizeSquareMetres(), 0.01);
        assertEquals(120.0, p.getCostPerNight(), 0.01);
        assertEquals("http://img.ie/1", p.getPhotoUrl());
    }

    @Test
    public void testPlotSetters() {
        Plot p = new Plot("P-1", "bungalow", false, 1, 2, 30.0, 50.0, "url1");
        p.setPlotId("P-2");
        p.setType("empty pitch");
        p.setHasPower(true);
        p.setBedrooms(0);
        p.setBeds(0);
        p.setSizeSquareMetres(25.0);
        p.setCostPerNight(30.0);
        p.setPhotoUrl("url2");

        assertEquals("P-2", p.getPlotId());
        assertEquals("empty pitch", p.getType());
        assertTrue(p.isHasPower());
        assertEquals(0, p.getBedrooms());
        assertEquals(0, p.getBeds());
        assertEquals(25.0, p.getSizeSquareMetres(), 0.01);
        assertEquals(30.0, p.getCostPerNight(), 0.01);
        assertEquals("url2", p.getPhotoUrl());
    }

    @Test
    public void testPlotFacilities() {
        Plot p = new Plot("P-1", "bungalow", true, 2, 4, 40.0, 70.0, "");
        p.addFacility("Air Conditioning");
        p.addFacility("BBQ");
        assertEquals(2, p.getFacilities().size());
        assertTrue(p.getFacilities().contains("BBQ"));
    }

    @Test
    public void testPlotRemoveBookingSuccessAndFail() {
        Plot p = new Plot("P-1", "bungalow", true, 2, 4, 40.0, 70.0, "");
        Booking b = new Booking("BK-9", 1, "A1", "P-1", LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 3), 140.0);
        p.addBooking(b);

        assertFalse(p.removeBooking("BK-WRONG"));
        assertTrue(p.removeBooking("bk-9")); // case-insensitive
        assertEquals(0, p.getBookings().size());
    }

    @Test
    public void testPlotToString() {
        Plot p = new Plot("P-5", "bungalow", true, 2, 4, 40.0, 85.0, "");
        String s = p.toString();
        assertTrue(s.contains("P-5"));
        assertTrue(s.contains("bungalow"));
        assertTrue(s.contains("85.0"));
    }

    // --- CampingArea Tests (15-19) ---

    @Test
    public void testCampingAreaConstructorAndSetters() {
        CampingArea area = new CampingArea("A-1", "Near river");
        assertEquals("A-1", area.getAreaId());
        assertEquals("Near river", area.getDescription());

        area.setAreaId("A-2");
        area.setDescription("Near forest");
        assertEquals("A-2", area.getAreaId());
        assertEquals("Near forest", area.getDescription());
    }

    @Test
    public void testCampingAreaFindPlotCaseInsensitive() {
        CampingArea area = new CampingArea("A-1", "Zone");
        Plot p = new Plot("Plot-X", "bungalow", true, 1, 2, 35.0, 60.0, "");
        area.addPlot(p);

        assertNotNull(area.findPlot("plot-x"));
        assertNull(area.findPlot("non-existent"));
    }

    @Test
    public void testCampingAreaRemovePlot() {
        CampingArea area = new CampingArea("A-1", "Zone");
        area.addPlot(new Plot("P1", "bungalow", true, 1, 2, 35.0, 60.0, ""));

        assertFalse(area.removePlot("P99"));
        assertTrue(area.removePlot("P1"));
        assertEquals(0, area.getPlots().size());
    }

    @Test
    public void testCampingAreaToString() {
        CampingArea area = new CampingArea("LakeZone", "Scenic");
        String s = area.toString();
        assertTrue(s.contains("LakeZone"));
        assertTrue(s.contains("Scenic"));
    }

    // --- Campsite Tests (19-24) ---

    @Test
    public void testCampsiteConstructorAndSetters() {
        Campsite c = new Campsite("Green Camp", "Wexford", 5, "053-111");
        assertEquals("Green Camp", c.getName());
        assertEquals("Wexford", c.getAddress());
        assertEquals(5, c.getStars());
        assertEquals("053-111", c.getContactInfo());

        c.setName("Blue Camp");
        c.setAddress("Dublin");
        c.setStars(3);
        c.setContactInfo("01-222");

        assertEquals("Blue Camp", c.getName());
        assertEquals("Dublin", c.getAddress());
        assertEquals(3, c.getStars());
        assertEquals("01-222", c.getContactInfo());
    }

    @Test
    public void testCampsiteDuplicateFacilityIgnored() {
        Campsite c = new Campsite("Camp", "Addr", 4, "123");
        c.addFacility("WiFi");
        c.addFacility("WiFi");
        assertEquals(1, c.getFacilities().size());
    }

    @Test
    public void testCampsiteFindAreaCaseInsensitive() {
        Campsite c = new Campsite("Camp", "Addr", 4, "123");
        c.addCampingArea(new CampingArea("North-1", "North"));
        assertNotNull(c.findCampingArea("north-1"));
        assertNull(c.findCampingArea("South-1"));
    }

    @Test
    public void testCampsiteToString() {
        Campsite c = new Campsite("Ocean View", "Tramore", 4, "051");
        String s = c.toString();
        assertTrue(s.contains("Ocean View"));
        assertTrue(s.contains("Tramore"));
    }

    // --- MyList & Manager Edge Cases (23-30) ---

    @Test
    public void testMyListWithIntegers() {
        MyList<Integer> nums = new MyList<>();
        nums.add(10);
        nums.add(20);
        nums.add(30);
        assertEquals(3, nums.size());
        assertEquals(20, nums.get(1));
    }

    @Test
    public void testMyListSingleElementRemove() {
        MyList<String> single = new MyList<>();
        single.add("Solo");
        assertTrue(single.remove("Solo"));
        assertTrue(single.isEmpty());
        assertNull(single.get(0));
    }

    @Test
    public void testMyListContainsOnEmptyList() {
        MyList<String> empty = new MyList<>();
        assertFalse(empty.contains("Test"));
    }

    @Test
    public void testManagerFindCampsiteNullSafe() {
        CampsiteManager m = new CampsiteManager();
        assertNull(m.findCampsite(null));
        assertFalse(m.addCampsite(null));
    }

    @Test
    public void testManagerAddGuestNullSafe() {
        CampsiteManager m = new CampsiteManager();
        assertFalse(m.addGuest(null));
        assertNull(m.findGuest(12345));
    }

    @Test
    public void testManagerCancelBookingNullSafe() {
        CampsiteManager m = new CampsiteManager();
        assertFalse(m.cancelBooking(null));
    }

    @Test
    public void testManagerSmartFindInvalidDates() {
        CampsiteManager m = new CampsiteManager();
        assertNull(m.smartFind(1, 500.0, LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 5), "", ""));
    }

    @Test
    public void testManagerRemoveNonExistentPlot() {
        CampsiteManager m = new CampsiteManager();
        assertFalse(m.removePlotWithReassignment("NoSite", "NoArea", "NoPlot"));
    }
}