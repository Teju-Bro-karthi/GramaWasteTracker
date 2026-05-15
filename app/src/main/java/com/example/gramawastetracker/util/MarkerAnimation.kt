package com.example.gramawastetracker.util

import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

object MarkerAnimation {

    private val animators = mutableMapOf<String, ValueAnimator>()

    fun animateMarkerToOsm(
        marker: Marker,
        mapView: MapView,
        target: GeoPoint,
        durationMs: Long = 2000,
        tag: String = "osm_default"
    ) {
        animators[tag]?.cancel()

        val start = marker.position

        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            setDuration(durationMs)
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                val fraction = anim.animatedFraction
                val lat = start.latitude + (target.latitude - start.latitude) * fraction
                val lng = start.longitude + (target.longitude - start.longitude) * fraction
                marker.position = GeoPoint(lat, lng)
                mapView.invalidate()
            }
        }

        animators[tag] = animator
        animator.start()
    }

    fun cancelAnimation(tag: String = "osm_default") {
        animators[tag]?.cancel()
        animators.remove(tag)
    }

    fun cancelAll() {
        animators.values.forEach { it.cancel() }
        animators.clear()
    }
}
