import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./AdminDashboard.css"; // ✅ import the CSS

function AdminDashboard() {
  const navigate = useNavigate();

  useEffect(() => {
    const role = "ROLE_ADMIN"; // localStorage.getItem("role");
    if (role !== "ROLE_ADMIN") navigate("/");
  }, [navigate]);

  return (
    <div className="admin-dashboard">
      <h2 className="admin-title">Tableau de bord - Administrateur</h2>

      <div className="admin-card-container">
        <div className="admin-card" onClick={() => navigate("/admin/products")}>
          <h3>🛍️ Produits</h3>
          <p>Ajouter, modifier ou supprimer des produits</p>
        </div>

        <div className="admin-card" onClick={() => navigate("/admin/orders")}>
          <h3>📦 Commandes</h3>
          <p>Voir et gérer les commandes clients</p>
        </div>

        <div className="admin-card" onClick={() => navigate("/admin/users")}>
          <h3>👥 Utilisateurs</h3>
          <p>Voir la liste des utilisateurs et leurs rôles</p>
        </div>

        <div className="admin-card" onClick={() => navigate("/admin/stats")}>
          <h3>📊 Statistiques</h3>
          <p>Analyser les ventes et performances</p>
        </div>
      </div>
    </div>
  );
}

export default AdminDashboard;
