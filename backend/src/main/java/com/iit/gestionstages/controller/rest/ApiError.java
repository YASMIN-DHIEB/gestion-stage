package com.iit.gestionstages.controller.rest;
import java.util.Map;
/** Same error format for every REST endpoint. */
public record ApiError(int status, String message, Map<String, String> fields) {
}
