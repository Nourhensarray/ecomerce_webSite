import React, { useEffect, useState } from 'react';
import { useLocation, Link } from 'react-router-dom';

const SearchResults = () => {
  const [results, setResults] = useState([]);
  const query = new URLSearchParams(useLocation().search).get('q');

  useEffect(() => {
    if (query) {
      fetch(`http://localhost:8080/api/product/search?q=${encodeURIComponent(query)}`)
        .then((res) => res.json())
        .then((data) => setResults(data))
        .catch((err) => console.error('Erreur de recherche :', err));
    }
  }, [query]);

  return (
    <section id="product1">
      <h2>Résultats de recherche pour : <span style={{ color: '#007BFF' }}>{query}</span></h2>

      {results.length === 0 ? (
        <p style={{ marginTop: '1rem' }}>Aucun produit trouvé.</p>
      ) : (
        <div className="pro-container">
          {results.map((product) => (
            <div className="pro" key={product.id}>
              <img src={product.img} alt={product.name} />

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
