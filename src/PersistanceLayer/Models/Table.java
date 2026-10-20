package PersistanceLayer.Models;

import PersistanceLayer.Enums.TableStatus;

import java.util.UUID;

public class Table {
    private UUID id;
    private String name;
    private Double xCoordinate;
    private Double yCoordinate;
    private TableStatus status;
}
