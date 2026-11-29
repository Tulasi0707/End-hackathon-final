import React, { useState, useRef } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authApi } from '../api/auth';
import { LogIn, AlertCircle, Terminal, KeyRound, ShieldCheck } from 'lucide-react';
import Captcha from '../components/Captcha';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [captchaInput, setCaptchaInput] = useState('');
  const [expectedCaptchaAnswer, setExpectedCaptchaAnswer] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const captchaRef = useRef(null);

  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const successMessage = location.state?.message;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    // Step 1: Frontend checks CAPTCHA answer locally
    const isValid = captchaRef.current
      ? captchaRef.current.isCorrect(captchaInput)
      : captchaInput.trim() === expectedCaptchaAnswer;

    if (!captchaInput.trim() || !isValid) {
      setError('Security verification failed: Incorrect CAPTCHA answer. Please try again.');
      setCaptchaInput('');
      if (captchaRef.current) {
        captchaRef.current.refresh();
      }
      return; // Do NOT call backend!
    }

    // Step 2: If CAPTCHA is correct, execute existing POST /auth/signin request
    setLoading(true);

    try {
      const data = await authApi.login({ username, password });
      
      // Store token and user role in state & localStorage
      login(data.token, {
        username: data.username || username,
        role: data.role,
      });

      // Role-based routing
      if (data.role === 'ADMIN') {
        navigate('/admin/dashboard');
      } else {
        navigate('/student/dashboard');
      }
    } catch (err) {
      console.error('Login error:', err);
      const msg = err.response?.data?.message || err.response?.data || 'Invalid credentials. Please verify your access details.';
      setError(typeof msg === 'string' ? msg : 'Authentication failed.');

      // Refresh CAPTCHA challenge on authentication error
      setCaptchaInput('');
      if (captchaRef.current) {
        captchaRef.current.refresh();
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: '460px', margin: '2.5rem auto' }}>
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
          marginTop: '0.25rem',
          lineHeight: 1.4
        }}>
          DISTRIBUTED ONLINE EXAMINATION<br />
          &amp; AUTOMATED EVALUATION ENGINE
        </p>
      </div>

      {/* Physical Skeuomorphic Chassis Panel */}
      <div className="card card-technical" style={{ padding: '2rem' }}>
        <div className="screw screw-tl" />
        <div className="screw screw-tr" />
        <div className="screw screw-bl" />
        <div className="screw screw-br" />

        {/* Terminal Header */}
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
                AUTHENTICATION TERMINAL
              </h2>
              <span style={{
                fontFamily: 'var(--font-mono)',
                fontSize: '0.65rem',
                color: 'var(--text-muted)',
                fontWeight: 700
              }}>
                GATEWAY 8080 // IDENTITY VERIFICATION
              </span>
            </div>
          </div>
          <span className="led-dot green" title="Gateway Online" />
        </div>

        {successMessage && (
          <div className="alert alert-success">
            <span>{successMessage}</span>
          </div>
        )}

        {error && (
          <div className="alert alert-danger">
            <AlertCircle size={16} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {/* USERNAME */}
          <div className="form-group">
            <label className="form-label" htmlFor="username">
              <span>USERNAME</span>
              <span className="req">[REQ]</span>
            </label>
            <input
              id="username"
              type="text"
              className="form-control"
              placeholder="e.g. operator / candidate"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              autoFocus
            />
          </div>

          {/* PASSWORD */}
          <div className="form-group">
            <label className="form-label" htmlFor="password">
              <span>PASSWORD</span>
              <span className="req">[REQ]</span>
            </label>
            <input
              id="password"
              type="password"
              className="form-control"
              placeholder="Enter cryptographic secret"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          {/* SECURITY CHECK (NUMERIC CAPTCHA) */}
          <div className="form-group" style={{ marginBottom: '1.5rem' }}>
            <Captcha
              ref={captchaRef}
              value={captchaInput}
              onChange={(e) => setCaptchaInput(e.target.value)}
              onAnswerChange={setExpectedCaptchaAnswer}
            />
          </div>

          {/* AUTHENTICATE BUTTON */}
          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', padding: '0.85rem' }}
            disabled={loading}
          >
            <LogIn size={16} />
            {loading ? 'AUTHENTICATING IDENTITY...' : 'AUTHENTICATE'}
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
          No candidate profile registered?{' '}
          <Link to="/signup" style={{ fontWeight: 800, color: 'var(--accent-orange)' }}>
            CREATE CREDENTIALS &rarr;
          </Link>
        </div>
      </div>
    </div>
  );
}
