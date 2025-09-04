import React, { useState, useEffect } from "react";
import { Link } from 'react-router-dom';

const categories = ["hommes", "femmes", "enfants"];

const ShopTabs = () => {
  const [products, setProducts] = useState([]);
  const [activeCat, setActiveCat] = useState("hommes");

  useEffect(() => {
  fetch("http://localhost:8080/api/products")
    .then((res) => res.json())
    .then((data) => {
      console.log("Réponse API:", data);
      setProducts(data.content || data);
    })
    .catch((err) => console.error(err));
}, []);


  // Filtrer les produits par catégorie active
  const filteredProducts = products.filter((p) => {
    // Adapter le type des produits pour correspondre aux catégories françaises
    if (activeCat === "hommes") return p.type === "men";
    if (activeCat === "femmes") return p.type === "women";
    if (activeCat === "enfants") return p.type === "kids";
    return false;
  });

  return (
    <div style={{ display: "flex", minHeight: "400px" }}>
      {/* Barre latérale des catégories */}
      <nav
        style={{
          minWidth: "150px",
          borderRight: "2px solid #eee",
          padding: "1rem",
          display: "flex",
          flexDirection: "column",
          gap: "15px",
        }}
      >
        {categories.map((cat) => (
          <div
            key={cat}
            onMouseEnter={() => setActiveCat(cat)}
            onClick={() => setActiveCat(cat)}
            style={{
              cursor: "pointer",
              padding: "8px 12px",
              borderRadius: "5px",
              backgroundColor: activeCat === cat ? "#c00d6c" : "transparent",
              color: activeCat === cat ? "#fff" : "#333",
              fontWeight: activeCat === cat ? "bold" : "normal",
              userSelect: "none",
              transition: "background-color 0.3s, color 0.3s",
            }}
          >
            {cat.charAt(0).toUpperCase() + cat.slice(1)}
          </div>
        ))}
      </nav>

      {/* Liste des produits */}
      <main
        style={{
          flexGrow: 1,
          padding: "1rem",
          display: "grid",
          gridTemplateColumns: "repeat(auto-fill,minmax(220px,1fr))",
          gap: "20px",
        }}
      >
        {filteredProducts.length === 0 ? (
          <p>Aucun produit disponible pour cette catégorie.</p>
        ) : (
          filteredProducts.map((product) => (
            <div
              key={product.id}
              style={{
                border: "1px solid #ddd",
                borderRadius: "8px",
                overflow: "hidden",
                boxShadow: "0 2px 8px rgba(0, 0, 0, 0.1)",
                transition: "transform 0.3s",
              }}
              onMouseEnter={(e) => (e.currentTarget.style.transform = "scale(1.05)")}
              onMouseLeave={(e) => (e.currentTarget.style.transform = "scale(1)")}
            >
              <img
                src={product.img}
                alt={product.name}
                style={{ width: "100%", height: "180px", objectFit: "cover" }}
              />
              <div style={{ padding: "10px" }}>
                <h4 style={{ margin: "0 0 8px" }}>{product.name}</h4>
                <p
                  style={{
                    fontSize: "14px",
                    color: "#666",
                    height: "40px",
                    overflow: "hidden",
                  }}
                >
                  {product.detail}
                </p>
                <h5 style={{ color: "#c00d6c" }}>{product.price} DT</h5>
              </div>
              <Link to={`/product/${product.id}`}>
                <span style={{ cursor: "pointer", fontSize: "20px", color: "#c00d6c" }}>
                  🛒
                </span>
              </Link>
            </div>
          ))
        )}
      </main>
    </div>
  );
};

export default ShopTabs;
