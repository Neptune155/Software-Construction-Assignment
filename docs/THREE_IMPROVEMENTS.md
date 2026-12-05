# Three Project Improvements

This update is based on the latest uploaded project archive. It preserves the existing Swing application, MVC/controller flow, four ranking strategies, BFS journey search, disruption Observer, and CSV persistence.

## 1. Nominatim API reliability and GUI integration

- The search form now has an optional address/landmark lookup for the starting station.
- Nominatim requests run in a `SwingWorker`, so the Swing event-dispatch thread is not blocked by network requests.
- A successful geocode is matched to the nearest station in the configured sample network using straight-line Haversine distance.
- The automatic selection is limited to 15 km because the sample network represents central Kuala Lumpur, not all Malaysian transport networks.
- The UI identifies the selected station and reports the estimated straight-line distance.
- HTTP 404, 429, 5xx, other non-2xx responses, malformed JSON, request timeout, and connection failure have separate user-facing messages.
- A successful result is cached for the current application session. The service now refreshes a cached query on later calls and falls back to the last-known result if the refresh fails or returns no matches.
- The Nominatim one-request-per-second interval and User-Agent header are retained.

The address lookup is an optional convenience. It does not change the origin/destination station model or the route-planning algorithms. It does not provide walking directions or live operator data.

## 2. Automated tests and JaCoCo

New tests cover:
- Nominatim HTTP 200, 400, 404, 429 and 500 responses.
- Successful JSON parsing, empty results, malformed JSON and invalid coordinates.
- Request timeouts.
- Last-known-result fallback and refresh of previously cached queries.
- Nearest-stop selection and empty/invalid inputs.
- Journey elapsed time, ride time, transfer waiting, delay totals and step-free endpoint accessibility.

JaCoCo was upgraded to 0.8.16. The official JaCoCo release notes state that 0.8.16 supports Java 27 class files, so it also supports Java 26 class files. `mvn clean verify` generates the HTML and XML coverage report under `target/site/jacoco/`.

No arbitrary overall coverage threshold has been added because the existing Swing view and controller do not currently have headless GUI tests. Review the generated report first, then set a realistic threshold based on the measured baseline.

## 3. Journey result presentation

Journey cards now distinguish:
- Total elapsed time, including transfer waiting and recorded delays.
- In-vehicle ride time.
- Sample fare.
- Number of transfers.
- Total transfer waiting and recorded delay minutes.

Each stop row displays whether step-free station access is available. Each service segment shows an access check based on the service and both endpoint stations. Transfer instructions identify the mode change, transfer station, estimated connection time, short connections, and interchange accessibility.

The existing `getTotalDurationMinutes()` value remains the sum of in-vehicle scheduled durations. It is not repurposed, so the existing ranking strategies retain their current behaviour.

## Local verification

From the project root:

```powershell
mvn clean verify
```

Open `target/site/jacoco/index.html` to inspect coverage.

## Manual GUI checklist

1. Start the application and search for a route using the existing station selectors.
2. Enter a central Kuala Lumpur address or landmark and use **Find nearest start**.
3. Confirm the nearest sample station is selected as the origin and the UI displays a straight-line distance.
4. Disable internet access or use an invalid address and confirm the UI remains responsive and displays a helpful message.
5. Inspect a journey with a transfer and confirm the mode change, waiting time, and interchange accessibility are shown.
6. Inspect a delayed trip and compare total elapsed time with ride time and delay minutes.
7. Open Disruption Management, report/resolve a test record, restart the application, and confirm `data/disruptions.csv` still restores the record.

The address lookup requires internet access to query Nominatim. If the API is unavailable, only a location previously geocoded during the current application session can be used as a last-known fallback.
