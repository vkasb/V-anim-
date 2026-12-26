package com.example.studio.render

import com.example.studio.model.CustomVehicleTemplate
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight thread-safe registry letting [StudioStageRenderer] and the MP4 exporter resolve
 * saved [CustomVehicleTemplate] definitions by ID without threading repository objects everywhere.
 */
object CustomVehicleRuntimeRegistry {
  private val vehicles = ConcurrentHashMap<String, CustomVehicleTemplate>()

  fun replaceAll(list: List<CustomVehicleTemplate>) {
    vehicles.clear()
    list.forEach { vehicles[it.id] = it }
  }

  fun put(vehicle: CustomVehicleTemplate) {
    vehicles[vehicle.id] = vehicle
  }

  fun remove(id: String) {
    vehicles.remove(id)
  }

  fun get(id: String): CustomVehicleTemplate? = vehicles[id]
}
