package jfx2web;

import javafx.event.EventHandler;
import javafx.event.EventType;

record Registered(EventType<?> type, EventHandler<?> handler, boolean filter) { }
