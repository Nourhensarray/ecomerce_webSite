import React, { useState } from 'react';
import axios from 'axios';
import { Link } from 'react-router-dom';

const SignUp = () => {
  const [address, setAddress] = useState('');
  const [name, setName] = useState('');
  const [gender, setGender] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validations simples
    if (!name.trim()) {
      alert('Veuillez entrer votre nom.');
      return;
    }
    if (!gender.trim()) {
      alert('Veuillez entrer votre genre.');
      return;
    }
    if (!email.trim()) {
      alert('Veuillez entrer votre email.');
      return;
    }
    if (!password.trim()) {
      alert('Veuillez entrer votre mot de passe.');
      return;
    }
    if (password !== confirmPassword) {
      alert('Les mots de passe ne correspondent pas.');
      return;
    }

    try {
      const response = await axios.post('http://localhost:8080/api/client/signup', {
        name,
        gender,
        email,
        password,
        address,
      });
      alert('Compte créé avec succès !');
      window.location.href = "/home";
      // Optionnel : vider le formulaire ou rediriger l’utilisateur ici
    } catch (error) {
      if (error.response && error.response.data) {
        alert(JSON.stringify(error.response.data));
      } else {
        alert('Une erreur est survenue. Veuillez réessayer.');
      }
    }
  };

  return (
    <div className="bg-light">
      <div className="container">
        <div
          className="row justify-content-center align-items-center"
          style={{ height: '100vh' }}
        >
          <div className="col-4">
            <div className="card shadow p-4">
              <h3 className="text-center mb-4">Inscription</h3>

              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label htmlFor="name" className="form-label">
                    Nom :
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    id="name"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="gender" className="form-label">
                    Genre :
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    id="gender"
                    value={gender}
                    onChange={(e) => setGender(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="address" className="form-label">
                    Adresse :
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    id="address"
                    value={address}
                    onChange={(e) => setAddress(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="email" className="form-label">
                    Email :
                  </label>
                  <input
                    type="email"
                    className="form-control"
                    id="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="password" className="form-label">
                    Mot de passe :
                  </label>
                  <input
                    type="password"
                    className="form-control"
                    id="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="confirmPassword" className="form-label">
                    Retapez le mot de passe :
                  </label>
                  <input
                    type="password"
                    className="form-control"
                    id="confirmPassword"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    required
                  />
                </div>

                <div className="d-grid">
                  <button type="submit" className="btn btn-primary">
                    S'inscrire
                  </button>
                </div>
              </form>

              <div className="mt-3 text-center">
                <Link to="/login">Vous avez déjà un compte ? Connectez-vous ici</Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SignUp;
