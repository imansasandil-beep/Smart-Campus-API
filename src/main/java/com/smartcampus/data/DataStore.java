package com.smartcampus.data;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// singleton data store - holds all rooms, sensors, and readings in memory
// uses ConcurrentHashMap so multiple requests can read/write safely at the same time
public class DataStore {

    private static volatile DataStore instance;

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    // ── Singleton ─────────────────────────────────────────────────

    private DataStore() {
        initSampleData();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // ── Sample Data ───────────────────────────────────────────────

    private void initSampleData() {
        // some rooms to start with
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("ENG-101", "Engineering Lab A", 30);
        Room r3 = new Room("SCI-201", "Science Lecture Hall", 120);

        // sensors assigned to those rooms
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 410.0, "LIB-301");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "ACTIVE", 25.0, "ENG-101");
        Sensor s4 = new Sensor("TEMP-002", "Temperature", "MAINTENANCE", 0.0, "SCI-201");

        // link each sensor to its room
        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s2.getId());
        r2.getSensorIds().add(s3.getId());
        r3.getSensorIds().add(s4.getId());

        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);

        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);
        sensors.put(s4.getId(), s4);

        // add some fake historical readings for TEMP-001 and CO2-001
        List<SensorReading> tempReadings = Collections.synchronizedList(new ArrayList<>());
        tempReadings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 120000, 21.8));
        tempReadings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 60000, 22.1));
        tempReadings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis(), 22.5));
        sensorReadings.put(s1.getId(), tempReadings);

        List<SensorReading> co2Readings = Collections.synchronizedList(new ArrayList<>());
        co2Readings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 30000, 405.0));
        co2Readings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis(), 410.0));
        sensorReadings.put(s2.getId(), co2Readings);

        sensorReadings.put(s3.getId(), Collections.synchronizedList(new ArrayList<>()));
        sensorReadings.put(s4.getId(), Collections.synchronizedList(new ArrayList<>()));
    }

    // ── Accessors ─────────────────────────────────────────────────

    public Map<String, Room> getRooms() {
        return rooms;
    }

    public Map<String, Sensor> getSensors() {
        return sensors;
    }

    public Map<String, List<SensorReading>> getSensorReadings() {
        return sensorReadings;
    }
}
