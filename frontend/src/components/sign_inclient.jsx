import React, { useState } from "react";
import axios from "axios";
import { useAuth } from "./AuthContext"; // ⚠️ chemin correct selon ton projet

import { Link, useNavigate } from "react-router-dom";
import AdminDashboard from './AdminDashboard.js';
// index.js or App.js
import 'bootstrap/dist/css/bootstrap.min.css';

const API_BASE = "http://localhost:8080/api/client"; // 🔧 à passer en variable d’env

const SignIn = () => {
  const navigate = useNavigate();
  const { setUser } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  /* -------------------------------------------------------------------- */
  /*  Gestion de la soumission                                            */
  /* -------------------------------------------------------------------- */
 const handleSubmit = async (e) => {
  e.preventDefault();

  if (!email.trim()) {
    alert("Veuillez entrer votre email.");
    return;
  }
  if (!password.trim()) {
    alert("Veuillez entrer votre mot de passe.");
    return;
  }

  console.groupCollapsed("%c🔑 Flux de connexion", "color:teal;font-weight:bold");
  console.log("📤 Données envoyées :", { email, password: "••••••" });

  try {
    const res = await axios.post(`${API_BASE}/signin`, { email, password });
    console.log("✅ Réponse brute Axios :", res);

    // ✅ Correction ici : inclure 'user' dans la destructuration
    const { user, token, redirectTo, message } = res.data;
    console.log("🎁 Données extraites :", { user, token, redirectTo, message });

    alert(message);

    // Stocker user complet dans localStorage
    const storedUser = {
      name: user.name,
      email: user.email,
      token: token,
    };
    localStorage.setItem("user", JSON.stringify(storedUser));
    localStorage.setItem("authToken", token);
    console.log("💾 Stocké dans localStorage :", storedUser);
    setUser(storedUser);
    // Redirection
    switch (redirectTo) {
      case "home":
        navigate("/home");
        break;
      case "admin":
        navigate("/AdminDashboard");
        break;
      default:
        console.warn("⚠️ Cible de redirection inconnue :", redirectTo);
        alert("Type d'utilisateur ou destination inconnue.");
    }
  } catch (err) {
    console.error("❌ Erreur lors de la connexion :", err);

    if (err.response) {
      const { status, data } = err.response;
      console.error("🚨 Réponse du serveur (status) :", status);
      console.error("🧾 Données de réponse :", data);
      alert(data?.message || "Erreur inconnue côté serveur.");
    } else if (err.request) {
      console.error("❌ Pas de réponse reçue. Requête :", err.request);
      alert("Pas de réponse du serveur. Vérifiez qu'il est démarré ou votre connexion réseau.");
    } else {
      console.error("❌ Erreur côté client :", err.message);
      alert("Erreur : " + err.message);
    }
  } finally {
    console.groupEnd();
  }
};


  /* -------------------------------------------------------------------- */
  /*  Rendu JSX                                                           */
  /* -------------------------------------------------------------------- */
  return (
    <div className="bg-light">
      <div className="container">
        <div
          className="row justify-content-center align-items-center"
          style={{ height: "100vh" }}
        >
          <div className="col-12 col-md-6 col-lg-4">
            <div className="card shadow p-4">
              <h3 className="text-center mb-4">Connexion</h3>

              <form onSubmit={handleSubmit} noValidate>
                <div className="mb-3">
                  <label htmlFor="login" className="form-label">
                    Votre email :
                  </label>
                  <input
                    type="email"
                    className="form-control"
                    id="login"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="pwd" className="form-label">
                    Mot de passe :
                  </label>
                  <input
                    type="password"
                    className="form-control"
                    id="pwd"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3 text-end">
                  <Link to="/forgot-password">Mot de passe oublié ?</Link>
                </div>

                <div className="d-grid">
                  <button type="submit" className="btn btn-primary">
                    Connexion
                  </button>
                </div>
              </form>

              <div className="mt-3 text-center">
                <Link to="/signup">Créer un compte</Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SignIn;
