import { useNavigate } from "react-router-dom";

export default function Home() {

  const navigate = useNavigate();

  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-gray-900 text-white">

      <h1 className="text-4xl font-bold mb-10">
        SANCHARI 
      </h1>
      <h1 className="text-4xl font-bold mb-10">
        🚗
      </h1>

      <div className="space-x-6">

        <button
          onClick={() => navigate("/login")}
          className="bg-blue-600 px-6 py-3 rounded-lg text-lg"
        >
          Login
        </button>

        <button
          onClick={() => navigate("/register")}
          className="bg-green-600 px-6 py-3 rounded-lg text-lg"
        >
          Register
        </button>

      </div>

    </div>
  );
}