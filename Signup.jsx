import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/auth';
import { UserPlus, AlertCircle, Terminal, Shield } from 'lucide-react';

export default function Signup() {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    role: 'STUDENT',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await authApi.signup(formData);
      navigate('/login', {
        state: { message: 'Profile registered successfully in Auth Registry. Please sign in.' },
      });
    } catch (err) {
      console.error('Signup error:', err);
      const msg = err.response?.data?.message || err.response?.data || 'Failed to create profile. Please check parameters.';
      setError(typeof msg === 'string' ? msg : 'Registration failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: '480px', margin: '2.5rem auto' }}>
      {/* Brand Header */}
      <div style={{ textAlign: 'center', marginBottom: '1.75rem' }}>
        <div style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: '0.45rem',
          fontFamily: 'var(--font-mono)',
          fontSize: '0.725rem',
          fontWeight: 800,
          letterSpacing: '0.12em',
          color: 'var(--accent-orange)',
          textTransform: 'uppercase',
          marginBottom: '0.4rem'
        }}>
          <span className="led-dot orange" />
          <span>PS012 // ENGINE CONSOLE</span>
        </div>
        <h1 style={{
          fontFamily: 'var(--font-heading)',
          fontSize: '1.85rem',
          fontWeight: 900,
          textTransform: 'uppercase',
          letterSpacing: '-0.02em',
          color: 'var(--text-primary)'
        }}>
          EDUASSESS GLOBAL
        </h1>
        <p style={{
          fontFamily: 'var(--font-mono)',
          color: 'var(--text-secondary)',
          fontSize: '0.75rem',
          fontWeight: 600,
          letterSpacing: '0.06em',
          textTransform: 'uppercase',
          marginTop: '0.25rem'
        }}>
          SECURE RBAC CREDENTIAL PROVISIONING
        </p>
      </div>

      {/* Skeuomorphic Panel */}
      <div className="card card-technical" style={{ padding: '2rem' }}>
        <div className="screw screw-tl" />
        <div className="screw screw-tr" />
        <div className="screw screw-bl" />
        <div className="screw screw-br" />

        <div style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          paddingBottom: '1rem',
          borderBottom: '1px solid var(--border-subtle)',
          marginBottom: '1.5rem'
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
            <div style={{
              width: '36px',
              height: '36px',
              borderRadius: 'var(--radius-sm)',
              backgroundColor: 'var(--bg-recessed)',
              boxShadow: 'var(--shadow-recessed)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'var(--accent-orange)'
            }}>
              <Terminal size={18} />
            </div>
            <div>
              <h2 style={{
                fontFamily: 'var(--font-heading)',
                fontSize: '1.05rem',
                fontWeight: 800,
                textTransform: 'uppercase',
                letterSpacing: '0.04em',
                lineHeight: 1.2
              }}>
                CREDENTIAL PROVISIONING
              </h2>
              <span style={{
                fontFamily: 'var(--font-mono)',
                fontSize: '0.65rem',
                color: 'var(--text-muted)',
                fontWeight: 700
              }}>
                AUTH-SERVICE 8081 // DIRECTORY ENTRY
              </span>
            </div>
          </div>
          <span className="led-dot green" title="Auth Service Active" />
        </div>

        {error && (
          <div className="alert alert-danger">
            <AlertCircle size={16} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label" htmlFor="username">
              <span>OPERATOR ID / USERNAME</span>
              <span className="req">[REQ]</span>
            </label>
            <input
              id="username"
              name="username"
              type="text"
              className="form-control"
              placeholder="e.g. j_miller"
              value={formData.username}
              onChange={handleChange}
              minLength={3}
              required
              autoFocus
            />
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="email">
              <span>OFFICIAL EMAIL ADDRESS</span>
              <span className="req">[REQ]</span>
            </label>
            <input
              id="email"
              name="email"
              type="email"
              className="form-control"
              placeholder="e.g. operator@eduassess.global"
              value={formData.email}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="password">
              <span>SECURITY SECRET / PASSWORD</span>
              <span className="req">[MIN 6 CHARS]</span>
            </label>
            <input
              id="password"
              name="password"
              type="password"
              className="form-control"
              placeholder="At least 6 characters"
              value={formData.password}
              onChange={handleChange}
              minLength={6}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: '1.75rem' }}>
            <label className="form-label" htmlFor="role">
              <span>AUTHORIZED ROLE PRIVILEGE</span>
              <span className="req">[RBAC]</span>
            </label>
            <select
              id="role"
              name="role"
              className="form-select"
              value={formData.role}
              onChange={handleChange}
              required
            >
              <option value="STUDENT">STUDENT (Execute Assessments, Access Transcripts)</option>
              <option value="ADMIN">ADMINISTRATOR (Author Exams, Configure Questions, Publish)</option>
            </select>
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', padding: '0.85rem' }}
            disabled={loading}
          >
            <UserPlus size={16} />
            {loading ? 'PROVISIONING IDENTITY...' : 'PROVISION ACCOUNT // COMPLETE'}
          </button>
        </form>

        <div style={{
          marginTop: '1.75rem',
          paddingTop: '1.25rem',
          borderTop: '1px solid var(--border-subtle)',
          textAlign: 'center',
          fontSize: '0.825rem',
          color: 'var(--text-secondary)'
        }}>
          Already provisioned?{' '}
          <Link to="/login" style={{ fontWeight: 800, color: 'var(--accent-orange)' }}>
            SIGN IN TO TERMINAL &rarr;
          </Link>
        </div>
      </div>
    </div>
  );
}
