package test;

import models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.time.LocalDate;

public class CampsiteSystemTest {

    private CampsiteManager manager;

    @BeforeEach
    public void setUp() {
        manager = new CampsiteManager();

        Campsite site = new Campsite("Sunny Valley", "Waterford Road", 4, "contact@sunny.ie");
        site.addFacility("Swimming Pool");
        site.addFacility("WiFi");
        manager.addCampsite(site);

        CampingArea area = new CampingArea("Area-A", "Quiet lakeside zone");
        manager.addCampingArea("Sunny Valley", area);

        Plot plot1 = new Plot("P1", "bungalow", true, 2, 4, 45.0, 80.0, "http://photo.com/1");
        manager.addPlot("Sunny Valley", "Area-A", plot1);

        Guest guest = new Guest(1, "John Doe", "1995-05-12", "Dublin", "0871234567", "john@mail.com", "VIP");
        manager.addGuest(guest);
    }

    @Test
    public void testDuplicateCampsiteRejected() {
        Campsite dup = new Campsite("Sunny Valley", "Other Addr", 3, "a@b.ie");
        assertFalse(manager.addCampsite(dup));
        assertEquals(1, manager.getCampsites().size());
    }

    @Test
    public void testCampingAreaIdentifierUniqueness() {
        CampingArea duplicateArea = new CampingArea("Area-A", "Duplicate area id");
        assertFalse(manager.addCampingArea("Sunny Valley", duplicateArea));
    }

    @Test
    public void testDuplicatePlotIdRejected() {
        Plot dupPlot = new Plot("P1", "empty pitch", false, 0, 0, 20.0, 25.0, "");
        assertFalse(manager.addPlot("Sunny Valley", "Area-A", dupPlot));
    }

    @Test
    public void testDuplicateGuestIdRejected() {
        Guest dupGuest = new Guest(1, "Jane Doe", "1990-01-01", "Cork", "0860000000", "jane@mail.com", "");
        assertFalse(manager.addGuest(dupGuest));
        assertEquals(1, manager.getGuests().size());
    }

    @Test
    public void testCampsiteFacilitiesCaseInsensitive() {
        Campsite site = manager.findCampsite("sunny valley");
        assertNotNull(site);
        assertTrue(site.hasFacility("wifi"));
        assertTrue(site.hasFacility("SWIMMING POOL"));
        assertFalse(site.hasFacility("Gym"));
    }

    @Test
    public void testPlotAvailabilityAndOverlap() {
        Plot plot = manager.findCampsite("Sunny Valley").findCampingArea("Area-A").findPlot("P1");

        Booking b1 = new Booking("BK-1", 1, "Area-A", "P1",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), 720.0);
        plot.addBooking(b1);

        // Overlapping dates
        assertFalse(plot.isAvailable(LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 15)));
        // Non-overlapping dates
        assertTrue(plot.isAvailable(LocalDate.of(2026, 6, 11), LocalDate.of(2026, 6, 20)));
        // Back-to-back (checkout day = next checkin day) should be allowed
        assertTrue(plot.isAvailable(LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 15)));
    }

    @Test
    public void testSuccessfulBookingCreation() {
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 5); // 4 nights * 80 = 320

        Booking booking = manager.addBooking(
                "Sunny Valley", "Area-A", 1, start, end,
                "bungalow", true, 40.0, 1, 500.0
        );

        assertNotNull(booking);
        assertEquals("P1", booking.getPlotId());
        assertEquals(320.0, booking.getTotalCost(), 0.01);
    }

    @Test
    public void testBookingFailsWhenOverBudget() {
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 6); // 5 nights * 80 = 400

        Booking booking = manager.addBooking(
                "Sunny Valley", "Area-A", 1, start, end,
                "bungalow", true, 40.0, 1, 300.0 // budget too low
        );
        assertNull(booking);
    }

    @Test
    public void testBookingFailsWithInvalidDateRange() {
        LocalDate start = LocalDate.of(2026, 7, 10);
        LocalDate end = LocalDate.of(2026, 7, 5); // end before start

        assertNull(manager.addBooking("Sunny Valley", "Area-A", 1, start, end, "bungalow", true, 0, 0, 1000.0));
        assertNull(manager.addBooking("Sunny Valley", "Area-A", 1, start, start, "bungalow", true, 0, 0, 1000.0));
    }

    @Test
    public void testBookingFailsWhenPowerRequiredButUnavailable() {
        Plot unpowered = new Plot("P-TENT", "empty pitch", false, 0, 0, 30.0, 20.0, "");
        manager.addPlot("Sunny Valley", "Area-A", unpowered);

        Booking booking = manager.addBooking(
                "Sunny Valley", "Area-A", 1,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 3),
                "empty pitch", true, 0, 0, 500.0 // requires power
        );
        assertNull(booking);
    }

    @Test
    public void testBookingFailsForUnknownGuestOrSite() {
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 3);

        assertNull(manager.addBooking("Sunny Valley", "Area-A", 999, start, end, "bungalow", true, 0, 0, 500.0));
        assertNull(manager.addBooking("Ghost Camp", "Area-A", 1, start, end, "bungalow", true, 0, 0, 500.0));
    }

    @Test
    public void testCancelBooking() {
        LocalDate start = LocalDate.of(2026, 8, 1);
        LocalDate end = LocalDate.of(2026, 8, 5);

        Booking booking = manager.addBooking("Sunny Valley", "Area-A", 1, start, end, "bungalow", true, 40.0, 1, 400.0);
        assertNotNull(booking);

        assertTrue(manager.cancelBooking(booking.getBookingId()));
        assertFalse(manager.cancelBooking("BK-9999")); // non-existent

        Plot plot = manager.findCampsite("Sunny Valley").findCampingArea("Area-A").findPlot("P1");
        assertTrue(plot.isAvailable(start, end));
    }

    @Test
    public void testSmartFindSuccess() {
        String result = manager.smartFind(
                3, 500.0,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 5),
                "Swimming Pool", "bungalow"
        );
        assertNotNull(result);
        assertTrue(result.contains("Sunny Valley"));
        assertTrue(result.contains("P1"));
    }

    @Test
    public void testSmartFindNoMatchWhenCriteriaTooStrict() {
        // Asking for 5 stars when campsite only has 4
        String resStars = manager.smartFind(5, 500.0, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 5), "WiFi", "bungalow");
        assertNull(resStars);

        // Asking for facility that doesn't exist
        String resFac = manager.smartFind(3, 500.0, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 5), "Helipad", "bungalow");
        assertNull(resFac);
    }

    @Test
    public void testRemovePlotWithReassignmentSameArea() {
        Plot plot2 = new Plot("P2", "bungalow", true, 2, 4, 50.0, 80.0, "http://photo.com/2");
        manager.addPlot("Sunny Valley", "Area-A", plot2);

        Booking b = manager.addBooking("Sunny Valley", "Area-A", 1,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 7), "bungalow", true, 40.0, 1, 600.0);
        assertEquals("P1", b.getPlotId());

        assertTrue(manager.removePlotWithReassignment("Sunny Valley", "Area-A", "P1"));
        assertEquals("P2", b.getPlotId());
        assertNull(manager.findCampsite("Sunny Valley").findCampingArea("Area-A").findPlot("P1"));
    }

    @Test
    public void testRemovePlotWithReassignmentAcrossAreas() {
        CampingArea areaB = new CampingArea("Area-B", "Forest zone");
        manager.addCampingArea("Sunny Valley", areaB);
        Plot plotB1 = new Plot("PB-1", "bungalow", true, 2, 4, 45.0, 80.0, "");
        manager.addPlot("Sunny Valley", "Area-B", plotB1);

        Booking b = manager.addBooking("Sunny Valley", "Area-A", 1,
                LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 14), "bungalow", true, 0, 0, 500.0);
        assertEquals("P1", b.getPlotId());

        assertTrue(manager.removePlotWithReassignment("Sunny Valley", "Area-A", "P1"));
        assertEquals("PB-1", b.getPlotId());
        assertEquals("Area-B", b.getCampingAreaId());
    }

    @Test
    public void testRemovePlotAbortsWhenNoAlternativeExists() {
        Booking b = manager.addBooking("Sunny Valley", "Area-A", 1,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 5), "bungalow", true, 0, 0, 500.0);
        assertNotNull(b);

        // No other bungalow exists -> removal must fail to protect data integrity
        assertFalse(manager.removePlotWithReassignment("Sunny Valley", "Area-A", "P1"));
        assertNotNull(manager.findCampsite("Sunny Valley").findCampingArea("Area-A").findPlot("P1"));
    }

    @Test
    public void testRemoveEmptyPlotWithoutBookings() {
        assertTrue(manager.removePlotWithReassignment("Sunny Valley", "Area-A", "P1"));
        assertNull(manager.findCampsite("Sunny Valley").findCampingArea("Area-A").findPlot("P1"));
    }

    @Test
    public void testResetSystem() {
        manager.reset();
        assertEquals(0, manager.getCampsites().size());
        assertEquals(0, manager.getGuests().size());
        assertNull(manager.findCampsite("Sunny Valley"));
    }

    @Test
    public void testSaveAndLoadPersistence() throws Exception {
        String testFile = "test_campsite_data.dat";

        try {
            manager.saveToFile(testFile);
            CampsiteManager loadedManager = CampsiteManager.loadFromFile(testFile);

            assertNotNull(loadedManager);
            assertNotNull(loadedManager.findCampsite("Sunny Valley"));
            assertNotNull(loadedManager.findGuest(1));
            assertEquals(1, loadedManager.getCampsites().size());
        } finally {
            File f = new File(testFile);
            if (f.exists()) {
                f.delete();
            }
        }
    }
}