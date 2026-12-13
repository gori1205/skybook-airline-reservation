"use strict";

const API = "/api";

const $ = (id) => document.getElementById(id);

// -------------------- API HELPER --------------------

async function api(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        credentials: "same-origin"
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(
            data.message ||
            data.error ||
            `Server error: ${response.status}`
        );
    }

    return data;
}

// -------------------- MESSAGE HELPER --------------------

function showMessage(id, text, type = "") {
    const element = $(id);

    if (!element) return;

    element.textContent = text;
    element.className = `form-message ${type}`;
}

// -------------------- SAFE TEXT ELEMENT --------------------

function createTextElement(tag, text, className = "") {
    const element = document.createElement(tag);
    element.textContent = text;

    if (className) {
        element.className = className;
    }

    return element;
}

// -------------------- AIRPORT DROPDOWNS --------------------

async function loadAirportOptions(sourceId, destinationId) {
    const source = $(sourceId);
    const destination = $(destinationId);

    if (!source || !destination) return;

    source.innerHTML = '<option value="">Loading airports...</option>';
    destination.innerHTML = '<option value="">Loading airports...</option>';

    try {
        const airports = await api(`${API}/airports`);

        if (!Array.isArray(airports)) {
            throw new Error("Invalid airport data received.");
        }

        source.innerHTML = '<option value="">Choose departure</option>';
        destination.innerHTML = '<option value="">Choose destination</option>';

        airports.forEach((airport) => {
            const label = `${airport.city} (${airport.airportCode})`;

            source.add(new Option(label, String(airport.airportId)));
            destination.add(new Option(label, String(airport.airportId)));
        });

        if (airports.length === 0) {
            showMessage(
                sourceId === "homeSource" ? "homeMessage" : "searchMessage",
                "No airports are available.",
                "error"
            );
        }

    } catch (error) {
        console.error("Airport loading error:", error);

        source.innerHTML = '<option value="">Unable to load airports</option>';
        destination.innerHTML = '<option value="">Unable to load airports</option>';

        showMessage(
            sourceId === "homeSource" ? "homeMessage" : "searchMessage",
            error.message,
            "error"
        );
    }
}

// -------------------- HOME PAGE --------------------

async function setupHomePage() {
    const form = $("homeSearchForm");

    if (!form) return;

    await loadAirportOptions("homeSource", "homeDestination");

    form.addEventListener("submit", (event) => {
        event.preventDefault();

        const source = $("homeSource").value;
        const destination = $("homeDestination").value;
        const departure = $("homeDeparture").value;
        const passengers = $("homePassengers").value;

        if (!source || !destination || !departure) {
            showMessage(
                "homeMessage",
                "Please complete all search fields.",
                "error"
            );
            return;
        }

        if (source === destination) {
            showMessage(
                "homeMessage",
                "Departure and destination must be different.",
                "error"
            );
            return;
        }

        if (new Date(departure) < new Date()) {
            showMessage(
                "homeMessage",
                "Please select a future departure date and time.",
                "error"
            );
            return;
        }

        const params = new URLSearchParams({
            source,
            destination,
            departure,
            passengers
        });

        window.location.href = `/flights?${params.toString()}`;
    });
}

// -------------------- FLIGHTS PAGE --------------------

async function setupFlightsPage() {
    const form = $("flightSearchForm");

    if (!form) return;

    await loadAirportOptions("source", "destination");

    const params = new URLSearchParams(window.location.search);

    if (params.get("source")) {
        $("source").value = params.get("source");
    }

    if (params.get("destination")) {
        $("destination").value = params.get("destination");
    }

    if (params.get("departure")) {
        $("departure").value = params.get("departure");
    }

    if (params.get("passengers")) {
        $("passengers").value = params.get("passengers");
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const source = $("source").value;
        const destination = $("destination").value;
        const departure = $("departure").value;
        const passengers = Number($("passengers").value);

        if (!source || !destination || !departure) {
            showMessage(
                "searchMessage",
                "Please complete all search fields.",
                "error"
            );
            return;
        }

        if (source === destination) {
            showMessage(
                "searchMessage",
                "Choose two different airports.",
                "error"
            );
            return;
        }

        if (new Date(departure) < new Date()) {
            showMessage(
                "searchMessage",
                "Please select a future departure date and time.",
                "error"
            );
            return;
        }

        if (!Number.isInteger(passengers) || passengers < 1) {
            showMessage(
                "searchMessage",
                "Enter a valid passenger count.",
                "error"
            );
            return;
        }

        const button = $("searchButton");
        const results = $("flightResults");
        const count = $("resultCount");

        button.disabled = true;
        button.textContent = "Searching...";
        results.innerHTML = "";
        count.textContent = "Searching...";
        showMessage("searchMessage", "");

        try {
            const flights = await api(
                `${API}/flights/search?sourceAirportId=${encodeURIComponent(source)}&destinationAirportId=${encodeURIComponent(destination)}`
            );

            if (!Array.isArray(flights)) {
                throw new Error("Invalid flight data received.");
            }

            const selectedDate = new Date(departure);

            const matchingFlights = flights.filter((flight) => {
                const flightDate = new Date(flight.departureTime);

                return (
                    flightDate >= selectedDate &&
                    Number(flight.availableSeats) >= passengers
                );
            });

            count.textContent =
                `${matchingFlights.length} flight(s) found`;

            if (matchingFlights.length === 0) {
                results.append(
                    createTextElement(
                        "div",
                        "No matching flights found. Try another date or route.",
                        "empty-state"
                    )
                );

                showMessage(
                    "searchMessage",
                    "No flights match your search.",
                    "error"
                );

                return;
            }

            matchingFlights.forEach((flight) => {
                const card = document.createElement("article");
                card.className = "flight-card";

                const airline = document.createElement("div");

                airline.append(
                    createTextElement(
                        "div",
                        flight.airlineName || "Airline",
                        "flight-airline"
                    ),
                    createTextElement(
                        "div",
                        flight.flightNumber || "Flight",
                        "flight-number"
                    )
                );

                const timing = document.createElement("div");

                timing.append(
                    createTextElement(
                        "div",
                        `Departure: ${new Date(flight.departureTime).toLocaleString()}`,
                        "flight-meta"
                    ),
                    createTextElement(
                        "div",
                        `Arrival: ${new Date(flight.arrivalTime).toLocaleString()}`,
                        "flight-meta"
                    ),
                    createTextElement(
                        "div",
                        `${flight.availableSeats} seats available`,
                        "flight-meta"
                    )
                );

                const price = document.createElement("div");

                price.append(
                    createTextElement(
                        "div",
                        `₹${Number(flight.price).toLocaleString("en-IN")}`,
                        "flight-price"
                    ),
                    createTextElement(
                        "small",
                        `Total for ${passengers}: ₹${(
                            Number(flight.price) * passengers
                        ).toLocaleString("en-IN")}`
                    )
                );

                const bookButton = document.createElement("a");

                bookButton.className = "button button-primary";
                bookButton.textContent = "Select flight →";

                bookButton.href =
                    `/booking?flightId=${encodeURIComponent(flight.flightId)}&passengers=${passengers}`;

                card.append(airline, timing, price, bookButton);
                results.append(card);
            });

            showMessage(
                "searchMessage",
                "Flights loaded successfully.",
                "success"
            );

        } catch (error) {
            console.error("Flight search error:", error);

            count.textContent = "Search failed";

            showMessage(
                "searchMessage",
                error.message,
                "error"
            );

        } finally {
            button.disabled = false;
            button.textContent = "Search flights →";
        }
    });

    if (
        params.get("source") &&
        params.get("destination") &&
        params.get("departure")
    ) {
        form.requestSubmit();
    }
}
// -------------------- BOOKING PAGE --------------------

async function setupBookingPage() {
    const form = $("bookingForm");

    if (!form) return;

    const params = new URLSearchParams(window.location.search);
    const flightId = params.get("flightId");

    const passengerCount = Math.max(
        1,
        Math.min(9, Number(params.get("passengers") || 1))
    );

    const passengerContainer = $("passengerFields");

    if (!flightId) {
        $("selectedFlight").textContent =
            "No flight selected. Please search for a flight first.";

        form.classList.add("hidden");
        return;
    }

    // Get the logged-in user from the server session.

    try {
        const currentUser = await api(`${API}/users/me`);
        const userIdInput = $("userId");

        if (userIdInput) {
            userIdInput.value = currentUser.userId;
            userIdInput.readOnly = true;
        }
    } catch (error) {
        window.location.replace("/login");
        return;
    }

    // Generate passenger forms.

    for (let i = 1; i <= passengerCount; i++) {
        const block = document.createElement("section");
        block.className = "passenger-block";

        block.append(
            createTextElement("h3", `Passenger ${i}`)
        );

        const grid = document.createElement("div");
        grid.className = "passenger-grid";

        const fields = [
            ["Full name", "text", "passengerName"],
            ["Age", "number", "age"],
            ["Gender", "select", "gender"]
        ];

        fields.forEach(([label, type, name]) => {
            const wrapper = document.createElement("label");
            wrapper.append(document.createTextNode(label));

            let input;

            if (type === "select") {
                input = document.createElement("select");

                input.add(new Option("Select gender", ""));

                ["Male", "Female", "Other"].forEach((gender) => {
                    input.add(new Option(gender, gender));
                });

            } else {
                input = document.createElement("input");
                input.type = type;

                if (name === "age") {
                    input.min = "1";
                    input.max = "120";
                }
            }

            input.required = true;
            input.dataset.field = name;

            wrapper.append(input);
            grid.append(wrapper);
        });

        block.append(grid);
        passengerContainer.append(block);
    }

    // Load selected flight.

    let selectedFlight;

    try {
        selectedFlight = await api(
            `${API}/flights/${encodeURIComponent(flightId)}`
        );

        $("selectedFlight").innerHTML = "";

        $("selectedFlight").append(
            createTextElement(
                "strong",
                `${selectedFlight.airlineName} · ${selectedFlight.flightNumber}`
            ),
            createTextElement(
                "div",
                `Departure: ${new Date(selectedFlight.departureTime).toLocaleString()}`
            ),
            createTextElement(
                "div",
                `Arrival: ${new Date(selectedFlight.arrivalTime).toLocaleString()}`
            ),
            createTextElement(
                "div",
                `Total amount: ₹${(
                    Number(selectedFlight.price) * passengerCount
                ).toLocaleString("en-IN")}`
            )
        );

    } catch (error) {
        $("selectedFlight").textContent = error.message;
        form.classList.add("hidden");
        return;
    }

    // Submit booking.

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const button = $("confirmBooking");

        button.disabled = true;
        button.textContent = "Processing...";

        try {
            // Verify the session before creating the booking.
            const currentUser = await api(`${API}/users/me`);

            const userIdInput = $("userId");

            if (userIdInput) {
                userIdInput.value = currentUser.userId;
                userIdInput.readOnly = true;
            }

            const passengers = [
                ...passengerContainer.querySelectorAll(".passenger-block")
            ].map((block) => {
                const getValue = (name) =>
                    block.querySelector(`[data-field="${name}"]`).value.trim();

                const passengerName = getValue("passengerName");
                const age = Number(getValue("age"));
                const gender = getValue("gender");

                if (
                    !passengerName ||
                    !Number.isInteger(age) ||
                    age < 1 ||
                    age > 120 ||
                    !gender
                ) {
                    throw new Error(
                        "Enter valid details for every passenger."
                    );
                }

                return {
                    passengerName,
                    age,
                    gender
                };
            });

            const booking = await api(`${API}/bookings`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    flightId: Number(flightId),
                    passengers
                })
            });

            $("bookingSuccess").classList.remove("hidden");
            $("bookingSuccess").innerHTML = "";

            $("bookingSuccess").append(
                createTextElement("h3", "Booking confirmed ✓"),
                createTextElement("p", `Booking ID: ${booking.bookingId}`),
                createTextElement(
                    "p",
                    `Total amount: ₹${booking.totalAmount}`
                ),
                createTextElement(
                    "p",
                    `Status: ${booking.bookingStatus}`
                )
            );

            // Demo payment section.

            const paymentLabel = document.createElement("label");
            paymentLabel.textContent = "Demo payment method";

            const paymentSelect = document.createElement("select");

            ["UPI", "CARD", "NETBANKING"].forEach((method) => {
                paymentSelect.add(new Option(method, method));
            });

            paymentLabel.append(paymentSelect);

            const paymentButton = document.createElement("button");

            paymentButton.type = "button";
            paymentButton.className = "button button-primary";
            paymentButton.textContent = "Make demo payment";

            paymentButton.addEventListener("click", async () => {
                paymentButton.disabled = true;

                try {
                    const payment = await api(`${API}/payments`, {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            bookingId: booking.bookingId,
                            paymentMethod: paymentSelect.value
                        })
                    });

                    showMessage(
                        "bookingMessage",
                        `Demo payment ${payment.paymentStatus}. Payment ID: ${payment.paymentId}`,
                        "success"
                    );

                    paymentButton.textContent = "Payment recorded ✓";

                } catch (error) {
                    showMessage(
                        "bookingMessage",
                        error.message,
                        "error"
                    );

                    paymentButton.disabled = false;
                }
            });

            $("bookingSuccess").append(paymentLabel, paymentButton);

            form.classList.add("hidden");

            showMessage(
                "bookingMessage",
                "Your reservation has been created.",
                "success"
            );

        } catch (error) {
            console.error("Booking error:", error);

            showMessage(
                "bookingMessage",
                error.message,
                "error"
            );

        } finally {
            button.disabled = false;
            button.textContent = "Confirm booking →";
        }
    });
}

// -------------------- MY BOOKINGS PAGE --------------------

async function setupBookingHistoryPage() {
    const form = $("bookingHistoryForm");

    if (!form) return;

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const output = $("bookingHistory");

        output.innerHTML = "";

        showMessage(
            "historyMessage",
            "Loading bookings..."
        );

        try {
            const currentUser = await api(`${API}/users/me`);
            const userId = Number(currentUser.userId);

            const historyUserIdInput = $("historyUserId");

            if (historyUserIdInput) {
                historyUserIdInput.value = userId;
                historyUserIdInput.readOnly = true;
            }

            const bookings = await api(
                `${API}/bookings/user/${userId}`
            );

            if (!Array.isArray(bookings)) {
                throw new Error("Invalid booking data received.");
            }

            if (bookings.length === 0) {
                output.append(
                    createTextElement(
                        "div",
                        "No bookings found for this user.",
                        "empty-state"
                    )
                );

                showMessage("historyMessage", "");
                return;
            }

            bookings.forEach((booking) => {
                const card = document.createElement("article");
                card.className = "record-card";

                card.append(
                    createTextElement(
                        "h3",
                        `Booking #${booking.bookingId}`
                    ),
                    createTextElement(
                        "p",
                        `Amount: ₹${booking.totalAmount}`
                    ),
                    createTextElement(
                        "p",
                        `Status: ${booking.bookingStatus}`
                    ),
                    createTextElement(
                        "p",
                        `Booked: ${booking.bookingDate || "Not available"}`
                    )
                );

                const actions = document.createElement("div");
                actions.className = "record-actions";

                // View passengers.

                const passengerButton = document.createElement("button");

                passengerButton.type = "button";
                passengerButton.className =
                    "button button-small button-muted";

                passengerButton.textContent = "View passengers";

                passengerButton.addEventListener("click", async () => {
                    try {
                        const passengers = await api(
                            `${API}/bookings/${booking.bookingId}/passengers`
                        );

                        const details = passengers.map((passenger) =>
                            `${passenger.passengerName} · ${passenger.age} · ${passenger.gender}`
                        ).join("\n");

                        alert(details || "No passenger details found.");

                    } catch (error) {
                        alert(error.message);
                    }
                });

                actions.append(passengerButton);

                // Payment history.

                const paymentLink = document.createElement("a");

                paymentLink.className =
                    "button button-small button-muted";

                paymentLink.textContent = "Payment history";

                paymentLink.href =
                    `/payments?bookingId=${booking.bookingId}`;

                actions.append(paymentLink);

                // Cancel booking.

                if (booking.bookingStatus !== "CANCELLED") {
                    const cancelButton = document.createElement("button");

                    cancelButton.type = "button";
                    cancelButton.className =
                        "button button-small button-danger";

                    cancelButton.textContent = "Cancel booking";

                    cancelButton.addEventListener("click", async () => {
                        const confirmed = confirm(
                            `Are you sure you want to cancel booking #${booking.bookingId}?`
                        );

                        if (!confirmed) return;

                        try {
                            const result = await api(
                                `${API}/bookings/${booking.bookingId}/cancel`,
                                {
                                    method: "PUT"
                                }
                            );

                            showMessage(
                                "historyMessage",
                                result.message ||
                                    "Booking cancelled successfully.",
                                "success"
                            );

                            form.requestSubmit();

                        } catch (error) {
                            showMessage(
                                "historyMessage",
                                error.message,
                                "error"
                            );
                        }
                    });

                    actions.append(cancelButton);
                }

                card.append(actions);
                output.append(card);
            });

            showMessage(
                "historyMessage",
                `${bookings.length} booking(s) found.`,
                "success"
            );

        } catch (error) {
            console.error("Booking history error:", error);

            showMessage(
                "historyMessage",
                error.message,
                "error"
            );
        }
    });

    // Automatically load bookings when the page opens.
    form.requestSubmit();
}
// -------------------- PAYMENTS PAGE --------------------

async function setupPaymentsPage() {
    const form = $("paymentHistoryForm");

    if (!form) return;

    const params = new URLSearchParams(window.location.search);

    if (params.get("bookingId")) {
        $("paymentBookingId").value = params.get("bookingId");
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const bookingId = Number($("paymentBookingId").value);
        const output = $("paymentHistory");

        output.innerHTML = "";

        showMessage(
            "paymentMessage",
            "Loading payment records..."
        );

        try {
            if (!Number.isInteger(bookingId) || bookingId < 1) {
                throw new Error("Enter a valid booking ID.");
            }

            // Verify the logged-in session.
            await api(`${API}/users/me`);

            const payments = await api(
                `${API}/payments/booking/${bookingId}`
            );

            if (!Array.isArray(payments)) {
                throw new Error("Invalid payment data received.");
            }

            if (payments.length === 0) {
                output.append(
                    createTextElement(
                        "div",
                        "No payment records found for this booking.",
                        "empty-state"
                    )
                );

                showMessage("paymentMessage", "");
                return;
            }

            payments.forEach((payment) => {
                const card = document.createElement("article");
                card.className = "record-card";

                card.append(
                    createTextElement(
                        "h3",
                        `Payment #${payment.paymentId}`
                    ),
                    createTextElement(
                        "p",
                        `Amount: ₹${payment.amount}`
                    ),
                    createTextElement(
                        "p",
                        `Method: ${payment.paymentMethod}`
                    ),
                    createTextElement(
                        "p",
                        `Status: ${payment.paymentStatus}`
                    ),
                    createTextElement(
                        "p",
                        `Date: ${payment.paymentDate || "Not available"}`
                    )
                );

                output.append(card);
            });

            showMessage(
                "paymentMessage",
                `${payments.length} payment record(s) found.`,
                "success"
            );

        } catch (error) {
            console.error("Payment history error:", error);

            showMessage(
                "paymentMessage",
                error.message,
                "error"
            );
        }
    });

    if (params.get("bookingId")) {
        form.requestSubmit();
    }
}
// -------------------- APPLICATION INITIALIZATION & AUTH --------------------

document.addEventListener("DOMContentLoaded", async () => {
    console.log("SkyBook frontend initialized.");

    const protectedPages = [
        "/booking",
        "/my-bookings",
        "/payments"
    ];

    const currentPath =
        window.location.pathname.replace(/\/$/, "") || "/";

    let currentUser = null;

    // Verify the server-side session.
    // sessionStorage is only used for displaying user information.

    try {
        currentUser = await api(`${API}/users/me`);

        if (currentUser && currentUser.userId != null) {
            sessionStorage.setItem(
                "userId",
                String(currentUser.userId)
            );

            sessionStorage.setItem(
                "userName",
                currentUser.name || "User"
            );

            sessionStorage.setItem(
                "userEmail",
                currentUser.email || ""
            );

        } else {
            currentUser = null;
        }

    } catch (error) {
        currentUser = null;

        sessionStorage.removeItem("userId");
        sessionStorage.removeItem("userName");
        sessionStorage.removeItem("userEmail");
    }

    // Protect frontend pages.

    if (protectedPages.includes(currentPath) && !currentUser) {
        window.location.replace("/login");
        return;
    }

    // -------------------- ACCOUNT NAVIGATION --------------------

    const accountNav = document.querySelector(".account-nav");

    if (accountNav) {
        accountNav.innerHTML = "";

        if (currentUser) {
            const welcome = document.createElement("span");

            welcome.className = "nav-user";
            welcome.textContent =
                `Welcome, ${currentUser.name || "User"}`;

            const logoutButton = document.createElement("button");

            logoutButton.type = "button";
            logoutButton.className = "button button-primary";
            logoutButton.id = "logoutButton";
            logoutButton.textContent = "Logout";

            logoutButton.addEventListener("click", async () => {
                logoutButton.disabled = true;

                try {
                    await api(`${API}/users/logout`, {
                        method: "POST"
                    });

                } catch (error) {
                    console.error("Logout error:", error);

                } finally {
                    sessionStorage.removeItem("userId");
                    sessionStorage.removeItem("userName");
                    sessionStorage.removeItem("userEmail");

                    window.location.replace("/");
                }
            });

            accountNav.append(welcome, logoutButton);

        } else {
            const loginLink = document.createElement("a");

            loginLink.className = "nav-cta";
            loginLink.href = "/login";
            loginLink.textContent = "Log in";

            const registerLink = document.createElement("a");

            registerLink.className = "button button-primary";
            registerLink.href = "/register";
            registerLink.textContent = "Create Account";

            accountNav.append(loginLink, registerLink);
        }
    }

    // -------------------- AUTO-FILL USER ID --------------------

    const bookingUserId = $("userId");

    if (bookingUserId && currentUser) {
        bookingUserId.value = currentUser.userId;
        bookingUserId.readOnly = true;
    }

    const historyUserId = $("historyUserId");

    if (historyUserId && currentUser) {
        historyUserId.value = currentUser.userId;
        historyUserId.readOnly = true;
    }

    // -------------------- REGISTRATION --------------------

    const registerForm = $("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", async (event) => {
            event.preventDefault();

            const name =
                $("registerName")?.value.trim() || "";

            const email =
                $("registerEmail")?.value.trim() || "";

            const phone =
                $("registerPhone")?.value.trim() || "";

            const password =
                $("registerPassword")?.value || "";

            const message = $("registerMessage");

            if (message) {
                message.textContent = "Creating your account...";
                message.className = "form-message";
            }

            try {
                const result = await api(`${API}/users/register`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        name,
                        email,
                        phone,
                        password
                    })
                });

                if (message) {
                    message.textContent =
                        `Account created successfully! Your User ID is ${result.userId}. Please log in.`;

                    message.className = "form-message success";
                }

                registerForm.reset();

            } catch (error) {
                if (message) {
                    message.textContent = error.message;
                    message.className = "form-message error";
                }
            }
        });
    }

    // -------------------- LOGIN --------------------

    const loginForm = $("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", async (event) => {
            event.preventDefault();

            const email =
                $("loginEmail")?.value.trim() || "";

            const password =
                $("loginPassword")?.value || "";

            const message = $("loginMessage");

            const submitButton =
                loginForm.querySelector('[type="submit"]');

            if (submitButton) {
                submitButton.disabled = true;
            }

            if (message) {
                message.textContent = "Logging in...";
                message.className = "form-message";
            }

            try {
                const result = await api(`${API}/users/login`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        email,
                        password
                    })
                });

                sessionStorage.setItem(
                    "userId",
                    String(result.userId)
                );

                sessionStorage.setItem(
                    "userName",
                    result.name || "User"
                );

                sessionStorage.setItem(
                    "userEmail",
                    result.email || email
                );

                if (message) {
                    message.textContent =
                        `Login successful! Welcome, ${result.name || "User"}.`;

                    message.className = "form-message success";
                }

                window.location.replace("/");

            } catch (error) {
                if (message) {
                    message.textContent = error.message;
                    message.className = "form-message error";
                }

                if (submitButton) {
                    submitButton.disabled = false;
                }
            }
        });
    }

    // -------------------- INITIALIZE PAGE FEATURES --------------------

    await setupHomePage();
    await setupFlightsPage();
    await setupBookingPage();

    setupBookingHistoryPage();
    setupPaymentsPage();
});