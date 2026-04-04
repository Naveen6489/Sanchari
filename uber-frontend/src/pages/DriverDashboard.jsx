import { useEffect, useState } from "react";
import api from "../api/axios";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
export default function DriverDashboard() {

  const [profile, setProfile] = useState(null);
  const [ride, setRide] = useState(null);
  const [rides, setRides] = useState([]);
  useEffect(() => {

  const socket = new SockJS("http://localhost:8080/ws");

  const stompClient = new Client({
    webSocketFactory: () => socket,

    onConnect: () => {

      console.log("WebSocket Connected");

      stompClient.subscribe("/topic/rides", (message) => {

        const newRide = JSON.parse(message.body);

        console.log("New ride received:", newRide);

        setRide(newRide);

      });

    },

    onStompError: (frame) => {
      console.error("WebSocket error:", frame);
    }
  });

  stompClient.activate();

  return () => {
    stompClient.deactivate();
  };

}, []);
  useEffect(() => {

  loadDriver();
  loadRide();
  loadPendingRides();

  const interval = setInterval(() => {
    loadPendingRides();
  }, 3000); // check every 3 seconds

  return () => clearInterval(interval);

}, []);

  const loadDriver = async () => {
    const res = await api.get("/drivers/profile");
    setProfile(res.data);
  };
  const loadRide = async () => {

    const res = await api.get("/rides/history/driver");

    // find active ride
    const activeRide = res.data.find(
      r => r.status === "ACCEPTED" || r.status === "STARTED"
    );

    if (activeRide) {
      setRide(activeRide);
    }

  };

  const loadPendingRides = async () => {
    try {

      const res = await api.get("/rides/driver/pending");

      setRides(res.data);

    } catch (err) {
      console.error(err);
    }
  };

  const goOnline = async () => {

    try {

      await api.put("/drivers/status", {
        status: "ONLINE"
      });

      await api.put("/drivers/location", {
        lat: 17.385044,
        lng: 78.486671
      });

      alert("Driver is now ONLINE");

      window.location.reload();

    } catch (err) {

      console.error(err);
      alert("Failed to go online");

    }

  };

  const goOffline = async () => {

    try {

      await api.put("/drivers/status", {
        status: "OFFLINE"
      });

      alert("Driver is now OFFLINE");

      window.location.reload();

    } catch (err) {

      console.error(err);
      alert("Failed to go offline");

    }

  };

  const acceptRide = async (rideId) => {

  try {

    const res = await api.put(`/rides/accept/${rideId}`);

    setRide(res.data);

    setRides([]);

    loadRide();   // 👈 add this line

  } catch (err) {

    console.error(err);
    alert("Failed to accept ride");

  }

};

  const startRide = async () => {

    const res = await api.put(`/rides/start/${ride.id}`);

    setRide(res.data);

  };

  const completeRide = async () => {

    const res = await api.put(`/rides/complete/${ride.id}`);

    setRide(res.data);

  };

  return (

    <div className="min-h-screen bg-gray-900 text-white p-10">

      <h1 className="text-3xl font-bold mb-6">
        Driver Dashboard
      </h1>

      {profile && (

        <div className="bg-gray-800 p-6 rounded-lg mb-8">

          <p>Name: {profile.user.name}</p>
          <p>Vehicle: {profile.vehicleType}</p>
          <p>Status: {profile.status}</p>

          <div className="mt-4 space-x-4">

            <button
              onClick={goOnline}
              className="bg-green-600 px-5 py-2 rounded-lg mr-3"
            >
              Go Online
            </button>

            <button
              onClick={goOffline}
              className="bg-red-600 px-5 py-2 rounded-lg"
            >
              Go Offline
            </button>

          </div>

        </div>

      )}

      {rides.length > 0 && (

        <div className="bg-gray-800 p-6 rounded-lg mb-8">

          <h2 className="text-xl mb-4">
            New Ride Request
          </h2>

          {rides.map((r) => (

            <div key={r.id} className="mb-4">

              <p>Pickup: {r.pickupAddress}</p>
              <p>Drop: {r.dropoffAddress}</p>

              <button
                onClick={() => acceptRide(r.id)}
                className="bg-green-600 px-4 py-2 rounded mt-2"
              >
                Accept Ride
              </button>

            </div>

          ))}

        </div>

      )}

      {ride && (

        <div className="bg-gray-800 p-6 rounded-lg">

          <h2 className="text-xl mb-4">
            Current Ride
          </h2>

          <p>Status: {ride.status}</p>
          <p>Pickup: {ride.pickupAddress}</p>
          <p>Drop: {ride.dropoffAddress}</p>

          <div className="mt-4 space-x-4">

            {ride.status === "ACCEPTED" && (

              <button
                onClick={startRide}
                className="bg-blue-600 px-4 py-2 rounded"
              >
                Start Ride
              </button>

            )}

            {ride.status === "STARTED" && (

              <button
                onClick={completeRide}
                className="bg-purple-600 px-4 py-2 rounded"
              >
                Complete Ride
              </button>

            )}

          </div>

        </div>

      )}

    </div>

  );

}