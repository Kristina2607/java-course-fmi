import java.time.LocalDateTime;

import bg.sofia.uni.fmi.mjt.parking.location.Location;
import bg.sofia.uni.fmi.mjt.parking.zone.BlueZone;
import bg.sofia.uni.fmi.mjt.parking.zone.GreenZone;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Car;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Jeep;
import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.sanction.Sanction;
import bg.sofia.uni.fmi.mjt.parking.sanction.TowAway;
import bg.sofia.uni.fmi.mjt.parking.sanction.WheelClamp;
import bg.sofia.uni.fmi.mjt.parking.UrbanMobilityCenter;
import bg.sofia.uni.fmi.mjt.parking.ParkingClientAPI;
import bg.sofia.uni.fmi.mjt.parking.ParkingInspectorAPI;

public class Main {

    public static void main(String[] args) {

        // 1. Създаваме зоните
        Location center = new Location(0, 0);

        BlueZone blueZone = new BlueZone("Center", center, 5);
        GreenZone greenZone = new GreenZone("Lozenets", center, 5, 10);

        UrbanMobilityCenter umc =
                new UrbanMobilityCenter(blueZone, greenZone);

        ParkingClientAPI client = umc;
        ParkingInspectorAPI inspector = umc;

        // 2. Тестваме регистрационните номера
        System.out.println("=== LICENSE PLATES ===");

        LicensePlate p1 = LicensePlate.parse("са 1234 вх");
        LicensePlate p2 = LicensePlate.parse("CA1234BX");

        check("Same normalized plate", p1 != null && p1.equals(p2));
        check("Invalid plate", LicensePlate.parse("ABC123") == null);
        check("Null plate", LicensePlate.parse(null) == null);

        // 3. Създаваме автомобили
        Vehicle car = new Car(p1);
        Vehicle jeep = new Jeep(LicensePlate.parse("CB5678AB"));

        // 4. Проверяваме зоните
        System.out.println("\n=== ZONES ===");

        Location inBlue = new Location(3, 4);   // distance = 5
        Location inGreen = new Location(6, 0);  // distance = 6
        Location outside = new Location(15, 0);

        check("Blue boundary", blueZone.contains(inBlue));
        check("Blue excludes green", !blueZone.contains(inGreen));
        check("Green includes distance 6", greenZone.contains(inGreen));
        check("Green excludes distance 5", !greenZone.contains(inBlue));
        check("Outside both zones",
                !blueZone.contains(outside) && !greenZone.contains(outside));
        check("Null location", !blueZone.contains(null));

        // 5. SMS плащания
        System.out.println("\n=== SMS PAYMENTS ===");

        LocalDateTime t = LocalDateTime.of(2026, 10, 27, 10, 0);

        check("Valid blue SMS",
                client.sendSms("1302", "са 1234 вх", t));

        check("Valid green SMS",
                client.sendSms("1303", "CB5678AB", t));

        check("Invalid SMS number",
                !client.sendSms("9999", "CA1234BX", t));

        check("Invalid plate SMS",
                !client.sendSms("1302", "INVALID", t));

        check("Null SMS",
                !client.sendSms(null, "CA1234BX", t));

        // 6. Проверяваме платено паркиране
        System.out.println("\n=== PAID PARKING ===");

        Sanction s1 = inspector.inspect(
                car, inBlue, t.plusMinutes(30));

        check("Car paid at 10:30", s1 == null);

        Sanction s2 = inspector.inspect(
                jeep, inGreen, t.plusMinutes(30));

        check("Jeep paid at 10:30", s2 == null);

        // 7. Проверяваме изтекло плащане
        System.out.println("\n=== UNPAID PARKING ===");

        Sanction s3 = inspector.inspect(
                car, inBlue, t.plusHours(1));

        check("TowAway after 1 hour",
                s3 instanceof TowAway);

        check("Car TowAway amount = 45",
                s3 != null && s3.getAmount() == 45);

        Sanction s4 = inspector.inspect(
                jeep, inGreen, t.plusHours(2));

        check("WheelClamp after 2 hours",
                s4 instanceof WheelClamp);

        check("Jeep WheelClamp amount = 35",
                s4 != null && s4.getAmount() == 35);

        // 8. Проверяваме неплатена зона
        System.out.println("\n=== WRONG ZONE ===");

        Sanction s5 = inspector.inspect(
                car, inGreen, t.plusMinutes(30));

        check("Blue payment does not cover green",
                s5 instanceof WheelClamp);

        // 9. Проверяваме място извън зоните
        System.out.println("\n=== OUTSIDE ZONES ===");

        check("No sanction outside zones",
                inspector.inspect(car, outside, t) == null);

        check("Null vehicle",
                inspector.inspect(null, inBlue, t) == null);

        // 10. Проверяваме два SMS-а
        System.out.println("\n=== OVERLAPPING PAYMENTS ===");

        client.sendSms("1302", "CA1234BX", t.plusMinutes(1));

        check("Paid at 11:00 by second SMS",
                inspector.inspect(car, inBlue, t.plusHours(1)) == null);

        check("Unpaid at 11:01",
                inspector.inspect(car, inBlue,
                        t.plusHours(1).plusMinutes(1)) instanceof TowAway);
    }

    private static void check(String name, boolean result) {
        System.out.println((result ? "PASS: " : "FAIL: ") + name);
    }
}

