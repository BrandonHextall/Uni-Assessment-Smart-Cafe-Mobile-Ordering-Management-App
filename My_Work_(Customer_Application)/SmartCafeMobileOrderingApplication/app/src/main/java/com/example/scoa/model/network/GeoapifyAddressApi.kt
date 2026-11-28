package com.example.scoa.model.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder

// Suggests possible addresses based on user input
internal sealed interface AddressSearchResult {
    // A successful request can return an empty list of suggestions
    data class Matches(
        val addresses: List<String>,
        val attributions: List<String>
    ) : AddressSearchResult

    object RateLimited : AddressSearchResult
    object Unavailable : AddressSearchResult
}

internal object GeoapifyAddressApi {
    private const val ENDPOINT = "https://api.geoapify.com/v1/geocode/autocomplete"

    // Search for address suggestions using the text entered so far
    suspend fun search(query: String, apiKey: String): AddressSearchResult =
        // Run the network request off the UI thread so the user can keep typing
        withContext(Dispatchers.IO) {
            // Make spaces and special characters safe to include in the URL
            val text = URLEncoder.encode(query, "UTF-8")
            val key = URLEncoder.encode(apiKey, "UTF-8")

            // Ask for up to 10 UK results in English, return in JSON format
            val url = URI.create(
                "$ENDPOINT?text=$text&filter=countrycode:gb&lang=en&limit=10&format=json&apiKey=$key"
            ).toURL()

            try {
                val connection = url.openConnection() as HttpURLConnection
                try {
                    connection.requestMethod = "GET"
                    // Set 5-second timeouts for the connection
                    connection.connectTimeout = 5_000
                    connection.readTimeout = 5_000
                    connection.instanceFollowRedirects = false
                    connection.setRequestProperty("Accept", "application/json")

                    when (connection.responseCode) {
                        HttpURLConnection.HTTP_OK -> {
                            // Read JSON response. `use` closes reader afterwards
                            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                            parseResults(body)
                        }
                        // Geoapify returns error code 429 for too many requests
                        429 -> AddressSearchResult.RateLimited
                        else -> AddressSearchResult.Unavailable
                    }
                } finally {
                    // Closes connections regardless of request success
                    connection.disconnect()
                }
            } catch (_: IOException) {
                AddressSearchResult.Unavailable
            } catch (_: JSONException) {
                AddressSearchResult.Unavailable
            }
        }

    // Collect address labels and their source credits from the response
    private fun parseResults(body: String): AddressSearchResult.Matches {
        val results = JSONObject(body).getJSONArray("results")

        // Keep original order, remove duplicates
        val addresses = linkedSetOf<String>()
        val attributions = linkedSetOf<String>()
        for (index in 0 until results.length()) {
            val result = results.optJSONObject(index) ?: continue
            // Keep buildings and results that have both a house number and a street
            val hasStreetNumber = result.stringOrEmpty("housenumber").isNotEmpty() &&
                result.stringOrEmpty("street").isNotEmpty()
            if (result.optString("result_type") != "building" && !hasStreetNumber) continue

            // Use Geoapify's formatted address as the text shown in the dropdown
            val address = result.stringOrEmpty("formatted")
            if (address.isEmpty()) continue
            addresses.add(address)

            // Keep credit for source of adddress, if provided
            val attribution = result.optJSONObject("datasource")?.stringOrEmpty("attribution").orEmpty()
            if (attribution.isNotEmpty()) attributions.add(attribution)
        }
        return AddressSearchResult.Matches(addresses.toList(), attributions.toList())
    }

    // Trims the text. Use empty string if value is missing or isn't text
    private fun JSONObject.stringOrEmpty(name: String): String =
        (opt(name) as? String).orEmpty().trim()
}
