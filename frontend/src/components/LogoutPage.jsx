import React from "react";
import { useAuth } from "./AuthContext";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

const LogoutPage = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    try {
      if (user?.token) {
        await fetch("http://localhost:8080/api/auth/logout", {
          method: "POST",
          headers: { Authorization: `Bearer ${user.token}` },
        });
      }
    } catch {
      // On ignore les erreurs côté backend
    } finally {
      logout(); // Vide le contexte + localStorage
      toast.info("Vous êtes déconnecté·e.");
      navigate("/login", { replace: true });
    }
  };

  return (
    <div style={{ textAlign: "center", marginTop: "100px", padding: "2rem" }}>
      <h2>Au revoir{user?.name ? `, ${user.name}` : ""} 👋</h2>
      <p>
        Vous êtes sur le point de vous déconnecter. Toutes vos sessions en cours
        seront terminées et vous serez redirigé·e vers la page de connexion.
      </p>
      <button
        onClick={handleLogout}
        style={{
          cursor: "pointer",
          padding: "0.6rem 1.2rem",
          fontSize: "1rem",
          borderRadius: "6px",
          backgroundColor: "#c00d6c",
          color: "#fff",
          border: "none",
          marginTop: "1rem",
        }}
        className="logout-button"
      >
        Se déconnecter maintenant
      </button>
      <p style={{ marginTop: "1rem", fontSize: "0.9rem", color: "#666" }}>
        Merci d'avoir utilisé notre application ! 💻
      </p>
    </div>
  );
};

export default LogoutPage;
