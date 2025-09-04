import React from 'react';
import { Link } from 'react-router-dom';

const ThankYouPage = () => {
  return (
    <div style={styles.container}>
  <h1>Merci pour votre commande !</h1>
  <p>Votre achat a été traité avec succès.</p>
  <p>Nous vous remercions pour votre confiance et espérons que vous apprécierez vos produits.</p>
  <Link to="/home" style={styles.link}>
    ← Retour à l'accueil
  </Link>
</div>

  );
};

const styles = {
  container: {
    textAlign: 'center',
    marginTop: '100px',
    fontFamily: 'Arial, sans-serif',
  },
  link: {
    display: 'inline-block',
    marginTop: '20px',
    textDecoration: 'none',
    color: '#007bff',
  },
};

export default ThankYouPage;
