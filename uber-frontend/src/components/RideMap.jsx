import { MapContainer, TileLayer, Marker, Popup } from "react-leaflet";

export default function RideMap({ riderLocation, driverLocation }) {

  return (
    <MapContainer
      center={riderLocation}
      zoom={13}
      style={{ height: "400px", width: "100%" }}
    >

      <TileLayer
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />

      {/* Rider Marker */}
      <Marker position={riderLocation}>
        <Popup>Rider Location</Popup>
      </Marker>

      {/* Driver Marker */}
      {driverLocation && (
        <Marker position={driverLocation}>
          <Popup>Driver Location</Popup>
        </Marker>
      )}

    </MapContainer>
  );
}