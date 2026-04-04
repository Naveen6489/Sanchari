import { useState, useEffect } from "react";
import api from "../api/axios";
import RideMap from "../components/RideMap";

export default function RiderDashboard() {

  const [ride, setRide] = useState(null);
  const [driverLocation, setDriverLocation] = useState(null);
  const [loading, setLoading] = useState(false);
  const [showCompletedPopup, setShowCompletedPopup] = useState(false);

  // Request Ride
  const requestRide = async () => {

    if (ride) {
      alert("You already have an active ride");
      return;
    }

    try {

      setLoading(true);

      const res = await api.post("/rides/request", {
        pickupLat: 17.385044,
        pickupLng: 78.486671,
        pickupAddress: "Hyderabad",
        dropoffLat: 17.45,
        dropoffLng: 78.38,
        dropoffAddress: "Gachibowli"
      });

      setRide(res.data);

    } catch (err) {

      alert(
        err.response?.data?.error ||
        err.response?.data?.message ||
        "Ride request failed"
      );

    } finally {
      setLoading(false);
    }

  };

  // Refresh ride status
  const refreshRide = async () => {

    try {

      const res = await api.get("/rides/history/rider");

      if (!res.data || res.data.length === 0) return;

      // find active ride
      const activeRide = res.data.find(
        r =>
          r.status === "REQUESTED" ||
          r.status === "ACCEPTED" ||
          r.status === "STARTED"
      );

      // ACTIVE RIDE FOUND
      if (activeRide) {

        setRide(activeRide);

        if (
          activeRide.driver &&
          activeRide.driver.currentLat &&
          activeRide.driver.currentLng
        ) {
          setDriverLocation([
            activeRide.driver.currentLat,
            activeRide.driver.currentLng
          ]);
        }

        return;
      }

      // If ride existed before and now completed
      const lastRide = res.data[0];

      if (
        ride && 
        lastRide.status === "COMPLETED" &&
        !showCompletedPopup
      ) {

        setRide(lastRide);
        setShowCompletedPopup(true);

      }

    } catch (err) {
      console.error(err);
    }

  };

  // Polling
  useEffect(() => {

    const interval = setInterval(() => {
      refreshRide();
    }, 3000);

    return () => clearInterval(interval);

  }, [ride, showCompletedPopup]);

  return (

    <div className="min-h-screen bg-gray-900 text-white p-10">

      <h1 className="text-3xl font-bold mb-6">
        Rider Dashboard
      </h1>

      <button
        onClick={requestRide}
        disabled={loading || ride}
        className="bg-blue-600 px-6 py-3 rounded-lg hover:bg-blue-700 disabled:bg-gray-500"
      >
        {loading
          ? "Finding Driver..."
          : ride
          ? "Ride Requested"
          : "Request Ride"}
      </button>

      {/* Ride Details */}

      {ride && (

        <div className="mt-8 bg-gray-800 p-6 rounded-lg">

          <h2 className="text-xl font-semibold mb-3">
            Ride Details
          </h2>

          <p>Status: {ride.status}</p>

          {(ride.status === "ACCEPTED" || ride.status === "STARTED") && ride.driver && (
            <>
              <p>Driver: {ride.driver.name}</p>
              <p>Vehicle: {ride.driver.vehicleType}</p>
            </>
          )}

          {/* Map */}

          {(ride.status === "ACCEPTED" || ride.status === "STARTED") &&
              driverLocation &&
              driverLocation[0] &&
              driverLocation[1] && (

              <div className="mt-6">

                <RideMap
                  riderLocation={[17.385044, 78.486671]}
                  driverLocation={driverLocation}
                />

              </div>

            )}

        </div>

      )}

      {/* Ride Completed Popup */}

      {showCompletedPopup && (

        <div className="fixed inset-0 flex items-center justify-center bg-black bg-opacity-60">

          <div className="bg-gray-800 p-6 rounded-lg text-center w-80">

            <h2 className="text-xl font-bold mb-4">
              Ride Completed 🎉
            </h2>

            <p className="mb-6">
              Thank you for riding with us!
            </p>

            <button
              onClick={() => {

                setShowCompletedPopup(false);
                setRide(null);
                setDriverLocation(null);

              }}
              className="bg-blue-600 px-6 py-2 rounded hover:bg-blue-700"
            >
              OK
            </button>

          </div>

        </div>

      )}

    </div>

  );

}