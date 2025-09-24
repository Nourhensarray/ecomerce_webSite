
 // si tu renommes le fichier
import { NavLink, Link,useNavigate } from "react-router-dom";
import { useAuth } from "./AuthContext";
import React, { useState } from "react"; // ⚠️ Assure-toi d’avoir useState ici

const Header = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const navigate = useNavigate(); // ✅ to redirect to another route

  const handleSearch = () => {
    if (searchTerm.trim() !== '') {
      navigate(`/search?q=${encodeURIComponent(searchTerm)}`); // ✅ redirect with query param
    }
  };
  // styles ...

  const styles = {
    searchContainer: {
  display: "flex",
  alignItems: "center",
  gap: "10px",
  flexGrow: 1,   // allows search to grow and fill space
  justifyContent: "center",
  marginLeft: "20px",
  marginRight: "20px",
  
},

    searchBox: {
      width: "300px",
      padding: "10px",
      border: "1px solid #ccc",
      borderRadius: "5px",
      fontSize: "16px",
      outline: "none",
      backgroundColor: "#fff", // très foncé
     color: "#000",  
    },
    searchButton: {
      padding: "10px 20px",
      backgroundColor: "rgb(192, 13, 108)",
      color: "white",
      border: "none",
      borderRadius: "5px",
      cursor: "pointer",
      fontSize: "16px",
      marginLeft: "10px",
    },
    logo: {
  width: "120px", // fixed width or maxWidth: "120px"
  height: "auto",
  objectFit: "contain",
},

    navbar: {
      listStyle: "none",
      display: "flex",
      gap: "10px",
      paddingLeft: 0,
      marginTop: 0,
    },
    navbarLink: {
      textDecoration: "none",
      color: "black",
    },
    navbarLinkActive: {
      textDecoration: "none",
      color: "rgb(192, 13, 108)",
      fontWeight: "bold",
    },
  };

  return (
    <section id="header">
      <Link to="/">
        <img src="/assets/logo1.png" alt="Logo" style={styles.logo} className="logo" />
      </Link>

      <div style={styles.searchContainer} className="search-container">
  <input
    type="text"
    className="search-box"
    placeholder="rechercher des produits..."
    style={styles.searchBox}
    value={searchTerm}
    onChange={(e) => setSearchTerm(e.target.value)}
  />
  <button
    style={styles.searchButton}
    className="search-button"
    onClick={handleSearch}
  >
    Rechercher 
  </button>
</div>
      <nav>
  <ul id="navbar" style={styles.navbar}>
    <li>
      <NavLink
        to="/home"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Accueil
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/aboutPage"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        À propos
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/contact"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Contact
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/blog"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Blog
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/login"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Connexion
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/shop"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Boutique
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/Cart"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        🛒
      </NavLink>
    </li>
    <li>
      <NavLink
        to="/logout"
        style={({ isActive }) =>
          isActive ? styles.navbarLinkActive : styles.navbarLink
        }
      >
        Déconnexion
      </NavLink>
    </li>
  </ul>
</nav>

  
    </section>
);
};

export default Header;
