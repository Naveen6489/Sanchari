import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

export default function Register() {

  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    phone: "",
    role: "RIDER",
    vehicleNumber: "",
    vehicleType: ""
  });

  const handleChange = (e) => {
    setForm({...form, [e.target.name]: e.target.value});
  };

  const handleRegister = async (e) => {
    e.preventDefault();

    try {

      if(form.role === "RIDER"){

        await api.post("/auth/register/rider",{
          name: form.name,
          email: form.email,
          password: form.password,
          phone: form.phone
        });

      } else {

        await api.post("/auth/register/driver",{
          name: form.name,
          email: form.email,
          password: form.password,
          phone: form.phone,
          vehicleNumber: form.vehicleNumber,
          vehicleType: form.vehicleType
        });

      }

      alert("Registration Successful");

      navigate("/");

    } catch(err){

      alert(err.response?.data?.error || "Registration failed");

    }
  };

  return (

    <div className="min-h-screen flex items-center justify-center bg-gray-900">

      <form
        onSubmit={handleRegister}
        className="bg-gray-800 p-8 rounded-xl w-96"
      >

        <h2 className="text-white text-2xl mb-6 text-center">
          Register
        </h2>

        <input
          name="name"
          placeholder="Name"
          className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
          onChange={handleChange}
          required
        />

        <input
          name="email"
          placeholder="Email"
          className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
          onChange={handleChange}
          required
        />

        <input
          name="password"
          type="password"
          placeholder="Password"
          className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
          onChange={handleChange}
          required
        />

        <input
          name="phone"
          placeholder="Phone"
          className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
          onChange={handleChange}
          required
        />

        <select
          name="role"
          className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
          onChange={handleChange}
        >

          <option value="RIDER">Rider</option>
          <option value="DRIVER">Driver</option>

        </select>

        {form.role === "DRIVER" && (

          <>
            <input
              name="vehicleNumber"
              placeholder="Vehicle Number"
              className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
              onChange={handleChange}
              required
            />

            <input
              name="vehicleType"
              placeholder="Vehicle Type"
              className="w-full p-3 mb-3 rounded bg-gray-700 text-white"
              onChange={handleChange}
              required
            />
          </>

        )}

        <button
          className="w-full bg-green-600 p-3 rounded text-white"
        >
          Register
        </button>

      </form>

    </div>
  );
}