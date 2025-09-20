import React, { useEffect, useState } from 'react';
import { useLocation, Link } from 'react-router-dom';

const SearchResults = () => {
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const query = new URLSearchParams(useLocation().search).get('q');

  useEffect(() => {
    if (query) {
      setLoading(true);
      setError(null);

      fetch(`http://localhost:8080/api/products/search?q=${encodeURIComponent(query)}`)
        .then((res) => {
          if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
          return res.json();
        })
        .then((data) => {
          // Vérifie que data est bien un tableau
          setResults(Array.isArray(data) ? data : []);
        })
        .catch((err) => {
          console.error('Erreur de recherche :', err);
          setError('Impossible de récupérer les résultats.');
          setResults([]);
        })
        .finally(() => setLoading(false));
    }
  }, [query]);

  return (
    <section id="product1">
      <h2>
        Résultats de recherche pour :{' '}
        <span style={{ color: '#007BFF' }}>{query}</span>
      </h2>

      {loading && <p>Chargement des résultats...</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {!loading && !error && results.length === 0 && (
        <p style={{ marginTop: '1rem' }}>Aucun produit trouvé.</p>
      )}

      {!loading && !error && results.length > 0 && (
        <div className="pro-container">
          {results.map((product) => (
            <div className="pro" key={product.id}>
              <img src={product.img} alt={product.name} className="product-img" />

              <div className="des">
                <h5>{product.name}</h5>
                <p style={{ fontSize: '14px', color: '#666' }}>{product.detail}</p>
                <h4>{product.price} DT</h4>
              </div>

              <Link to={`/product/${product.id}`}>
                <i className="fal fa-shopping-cart cart">🛒</i>
              </Link>
            </div>
          ))}
        </div>
      )}
    </section>
  );
};

export default SearchResults;
