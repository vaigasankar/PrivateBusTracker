const API = {
    buses: "/api/buses",
    routes: "/api/routes",
    stops: "/api/stops",
    routeStops: "/api/route-stops",
    schedules: "/api/schedules",
    availability: "/api/availability",
    scheduleStopTimes: "/api/schedule-stop-times"
};

let allBuses = [];
let allRoutes = [];
let allStops = [];
let allRouteStops = [];
let allSchedules = [];
let allAvailability = [];
let allScheduleStopTimes = [];

const resultsContainer = document.getElementById("searchResults");


// ========================================
// COMMON HELPER FUNCTIONS
// ========================================

function getToday() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    return year + "-" + month + "-" + day;
}


function getArray(data) {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    if (data && Array.isArray(data.data)) return data.data;
    return [];
}


function valueOf(object, ...names) {
    for (const name of names) {
        if (object && object[name] !== undefined && object[name] !== null) {
            return object[name];
        }
    }
    return null;
}


function getId(object) {
    return valueOf(object, "id");
}


function getBusId(schedule) {
    return valueOf(schedule, "busId") ?? getId(schedule.bus);
}


function getRouteId(schedule) {
    return valueOf(schedule, "routeId") ?? getId(schedule.route);
}


function getRouteStopRouteId(item) {
    return valueOf(item, "routeId") ?? getId(item.route);
}


function getRouteStopStopId(item) {
    return valueOf(item, "stopId") ?? getId(item.stop);
}


function getBusName(bus) {
    return valueOf(bus, "busName", "name") || "Unknown Bus";
}


function getStopName(stop) {
    return valueOf(stop, "stopName", "name", "location") || "Unknown stop";
}


function getRouteStart(route) {
    return valueOf(route, "startingPoint", "source", "fromLocation") || "";
}


function getRouteDestination(route) {
    return valueOf(route, "destination", "toLocation") || "";
}


function getRouteName(route) {
    return valueOf(route, "routeName", "name") ||
        (getRouteStart(route) + " - " + getRouteDestination(route));
}


function normalizeLocation(value) {
    return String(value || "").trim().toLowerCase();
}


// ========================================
// LOAD DATA FROM BACKEND
// ========================================

async function loadData() {
    try {
        resultsContainer.innerHTML =
            "<p class='loading'>Loading bus information...</p>";

        const responses = await Promise.all([
            fetch(API.buses),
            fetch(API.routes),
            fetch(API.stops),
            fetch(API.routeStops),
            fetch(API.schedules),
            fetch(API.availability)
        ]);

        const apiNames = ["Buses", "Routes", "Stops", "Route Stops", "Schedules", "Availability"];

        responses.forEach((response, index) => {
            console.log(apiNames[index], "Status:", response.status, "URL:", response.url);
        });

        if (responses.some(response => !response.ok)) {
            throw new Error("Could not load all bus information. Check API responses.");
        }

        const [buses, routes, stops, routeStops, schedules, availability] =
            await Promise.all(responses.map(response => response.json()));

        allBuses = getArray(buses);
        allRoutes = getArray(routes);
        allStops = getArray(stops);
        allRouteStops = getArray(routeStops);
        allSchedules = getArray(schedules);
        allAvailability = getArray(availability);

        console.log("Bus data loaded:", allBuses);
        console.log("Route data loaded:", allRoutes);
        console.log("Stop data loaded:", allStops);
        console.log("Route-stop data loaded:", allRouteStops);
        console.log("Schedule data loaded:", allSchedules);
        console.log("Availability data loaded:", allAvailability);

        resultsContainer.innerHTML =
            "<p class='empty-state'>Search for a bus to see its route and timings.</p>";

    } catch (error) {
        console.error("Loading error:", error);
        resultsContainer.innerHTML =
            "<p class='error-message'>Unable to load bus information. Please check whether the server is running.</p>";
    }
}


// ========================================
// SWITCH SEARCH TABS
// ========================================

function showSearch(type) {
    const nameForm = document.getElementById("nameSearch");
    const routeForm = document.getElementById("routeSearch");
    const nameTab = document.getElementById("nameTab");
    const routeTab = document.getElementById("routeTab");
    const routeCaption = document.getElementById("routeCaption");

    if (type === "name") {
        nameForm.classList.remove("hidden");
        routeForm.classList.add("hidden");
        nameTab.classList.add("active");
        routeTab.classList.remove("active");
        if (routeCaption) routeCaption.style.display = "none";
    } else {
        routeForm.classList.remove("hidden");
        nameForm.classList.add("hidden");
        routeTab.classList.add("active");
        nameTab.classList.remove("active");
        if (routeCaption) routeCaption.style.display = "flex";
    }

    resultsContainer.innerHTML = "";
}


// ========================================
// GET TODAY'S BUS AVAILABILITY
// ========================================

function getTodayStatus(schedule) {
    const scheduleId = getId(schedule);
    const today = getToday();

    const record = allAvailability.find(item => {
        const itemScheduleId =
            valueOf(item, "busScheduleId", "scheduleId") ??
            getId(item.busSchedule);

        const date = valueOf(item, "availabilityDate", "date");

        return (
            String(itemScheduleId) === String(scheduleId) &&
            String(date).slice(0, 10) === today
        );
    });

    if (!record) {
        return { status: "NOT UPDATED", reason: "" };
    }

    return {
        status: valueOf(record, "status", "availabilityStatus") || "NOT UPDATED",
        reason: valueOf(record, "reason", "cancellationReason") || ""
    };
}


// ========================================
// GET STOPS FOR A PARTICULAR ROUTE
// ========================================

function getStopsForRoute(routeId) {
    return allRouteStops
        .filter(item => String(getRouteStopRouteId(item)) === String(routeId))
        .sort((a, b) => Number(a.stopOrder || 0) - Number(b.stopOrder || 0))
        .map(item => {
            const stop = item.stop;
            return {
                id: getId(item),
                name: stop ? getStopName(stop) : "Unknown stop",
                arrivalTime: item.arrivalTime || "Not available"
            };
        });
}


async function loadScheduleStopTimes(scheduleId, stops) {
    return stops;
}


// ========================================
// BUILD COMPLETE ROUTE LOCATION SEQUENCE
// ========================================

function getRouteLocationSequence(route, stops) {
    const locations = [];
    const start = getRouteStart(route);
    const destination = getRouteDestination(route);

    if (start) locations.push(start);

    stops.forEach(stop => {
        if (
            normalizeLocation(locations[locations.length - 1]) !==
            normalizeLocation(stop.name)
        ) {
            locations.push(stop.name);
        }
    });

    if (
        destination &&
        normalizeLocation(locations[locations.length - 1]) !==
        normalizeLocation(destination)
    ) {
        locations.push(destination);
    }

    return locations;
}


// ========================================
// BUILD BUS RESULTS
// ========================================

function buildBusResults() {
    return allSchedules.map(schedule => {
        const busId = getBusId(schedule);
        const routeId = getRouteId(schedule);

        const bus = allBuses.find(item =>
            String(getId(item)) === String(busId)
        ) || schedule.bus;

        const route = allRoutes.find(item =>
            String(getId(item)) === String(routeId)
        ) || schedule.route;

        if (!bus || !route) return null;

        const stops = getStopsForRoute(routeId);

        return {
            schedule: schedule,
            bus: bus,
            route: route,
            stops: stops,
            locations: getRouteLocationSequence(route, stops),
            status: getTodayStatus(schedule)
        };
    }).filter(Boolean);
}


// ========================================
// SEARCH BY BUS NAME
// ========================================

document.getElementById("nameSearch").addEventListener("submit", function(event) {
    event.preventDefault();

    const searchName = normalizeLocation(
        document.getElementById("busName").value
    );

    if (!searchName) {
        alert("Please enter a bus name.");
        return;
    }

    const results = buildBusResults().filter(item =>
        normalizeLocation(getBusName(item.bus)).includes(searchName)
    );

    displayResults(results);
});


// ========================================
// SEARCH BY FROM AND TO LOCATIONS
// ========================================

document.getElementById("routeSearch").addEventListener("submit", function(event) {
    event.preventDefault();

    const from = normalizeLocation(
        document.getElementById("fromLocation").value
    );
    const to = normalizeLocation(
        document.getElementById("toLocation").value
    );

    if (!from || !to) {
        alert("Please enter both starting and destination locations.");
        return;
    }

    if (from === to) {
        alert("Starting location and destination cannot be the same.");
        return;
    }

    const results = buildBusResults().filter(item => {
        const fromIndex = item.locations.findIndex(location =>
            normalizeLocation(location) === from
        );
        const toIndex = item.locations.findIndex(location =>
            normalizeLocation(location) === to
        );
        return fromIndex !== -1 && toIndex !== -1 && toIndex > fromIndex;
    });

    displayResults(results);
});


// ========================================
// DISPLAY SEARCH RESULTS
// ========================================

function displayResults(results) {
    if (!results || results.length === 0) {
        resultsContainer.innerHTML =
            "<p class='empty-state'>No buses found for your search.</p>";
        return;
    }

    window.currentBusResults = results;

    let html =
        "<h3 class='results-title'>" +
        results.length +
        " bus schedule(s) found</h3>" +
        "<div class='bus-results'>";

    results.forEach(function(item, index) {
        html +=
            "<article class='bus-card'>" +
                "<div class='bus-card-header'>" +
                    "<div>" +
                        "<h3>" + escapeHTML(getBusName(item.bus)) + "</h3>" +
                        "<p>" + escapeHTML(
                            valueOf(item.bus, "registrationNumber", "busNumber", "number") ||
                            "Number not available"
                        ) + "</p>" +
                    "</div>" +
                    "<span class='status-badge " +
                        getStatusClass(item.status.status) + "'>" +
                        escapeHTML(item.status.status) +
                    "</span>" +
                "</div>" +
                "<div class='route-line'>" +
                    escapeHTML(getRouteName(item.route)) +
                "</div>" +
                "<p class='departure-time'>Departure: <strong>" +
                    escapeHTML(
                        valueOf(item.schedule, "departureTime", "startTime") ||
                        "Not available"
                    ) +
                "</strong></p>" +
                "<button class='details-btn' onclick='showBusDetails(" +
                    index +
                ")'>View Bus Details →</button>" +
            "</article>";
    });

    html += "</div>";
    resultsContainer.innerHTML = html;
}


// ========================================
// SHOW COMPLETE BUS DETAILS
// ========================================

async function showBusDetails(index) {
    const item = window.currentBusResults[index];
    if (!item) return;

    closeBusDetails();

    const detailsContainer = document.createElement("div");
    detailsContainer.className = "bus-details";
    detailsContainer.innerHTML = "<p class='loading'>Loading stop timings...</p>";

    resultsContainer.appendChild(detailsContainer);
    detailsContainer.scrollIntoView({ behavior: "smooth", block: "start" });

    await loadScheduleStopTimes(getId(item.schedule), item.stops);

    let stopsHTML = "";

    if (item.stops.length > 0) {
        item.stops.forEach(function(stop, stopIndex) {
            stopsHTML +=
                "<div class='stop-item'>" +
                    "<span class='stop-number'>" + (stopIndex + 1) + "</span>" +
                    "<div>" +
                        "<strong>" + escapeHTML(stop.name) + "</strong>" +
                        "<p>Arrival: " + escapeHTML(stop.arrivalTime) + "</p>" +
                    "</div>" +
                "</div>";
        });
    } else {
        stopsHTML = "<p>No stop information available.</p>";
    }

    let detailsHTML =
        "<button class='close-details' onclick='closeBusDetails()'>✕ Close</button>" +
        "<h2>" + escapeHTML(getBusName(item.bus)) + "</h2>" +
        "<div class='details-info'>" +
            "<p><strong>Bus Number:</strong> " +
                escapeHTML(valueOf(item.bus, "registrationNumber") || "Not available") + "</p>" +
            "<p><strong>Route:</strong> " + escapeHTML(getRouteName(item.route)) + "</p>" +
            "<p><strong>Departure Time:</strong> " +
                escapeHTML(valueOf(item.schedule, "departureTime") || "Not available") + "</p>" +
            "<p><strong>Today's Status:</strong> " + escapeHTML(item.status.status) + "</p>";

    if (item.status.reason) {
        detailsHTML +=
            "<p><strong>Reason:</strong> " + escapeHTML(item.status.reason) + "</p>";
    }

    detailsHTML +=
        "</div>" +
        "<h3 class='stops-heading'>Route Stops &amp; Arrival Timings</h3>" +
        "<div class='stop-timeline'>" + stopsHTML + "</div>";

    detailsContainer.innerHTML = detailsHTML;
}


// ========================================
// CLOSE BUS DETAILS
// ========================================

function closeBusDetails() {
    const details = document.querySelector(".bus-details");
    if (details) details.remove();
}


// ========================================
// HTML SECURITY
// ========================================

function escapeHTML(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}


// ========================================
// BUS STATUS CSS CLASS
// ========================================

function getStatusClass(status) {
    const value = String(status).toUpperCase();
    if (value === "RUNNING") return "status-running";
    if (value === "NOT_RUNNING") return "status-not-running";
    return "status-unknown";
}


// ========================================
// START APPLICATION
// ========================================

document.addEventListener("DOMContentLoaded", function() {
    loadData();
});


// ========================================
// UI-ONLY HELPERS (no backend impact)
// ========================================

if (typeof window.swapLocations !== "function") {
    window.swapLocations = function() {
        const a = document.getElementById("fromLocation");
        const b = document.getElementById("toLocation");
        if (!a || !b) return;
        const t = a.value;
        a.value = b.value;
        b.value = t;
    };
}