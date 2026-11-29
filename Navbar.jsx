import React from 'react';
import { Link, NavLink, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { 
  Shield, 
  LayoutDashboard, 
  PlusCircle, 
  FileText, 
  LogOut, 
  User, 
  Terminal, 
  Layers,
  Activity,
  Users,
  MessageSquare
} from 'lucide-react';

export default function Navbar() {
  const { isAuthenticated, user, role, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const isLandingPage = location.pathname === '/' && !isAuthenticated;

  const scrollToSection = (id) => {
    if (location.pathname !== '/') {
      navigate('/');
      setTimeout(() => {
        const el = document.getElementById(id);
        if (el) el.scrollIntoView({ behavior: 'smooth' });
      }, 100);
    } else {
      const el = document.getElementById(id);
      if (el) el.scrollIntoView({ behavior: 'smooth' });
    }
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        {/* Brand Treatment */}
        <Link 
          to={isAuthenticated ? (role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard') : '/'} 
          className="brand"
        >
          <div className="brand-icon">
            <Terminal size={20} />
          </div>
          <div className="brand-text">
            <span className="brand-name">EduAssess Global</span>
            <span className="brand-sub">PS012 // ENGINE CONSOLE</span>
          </div>
        </Link>

        {/* Navigation items */}
        <nav>
          <ul className="nav-links">
            {isAuthenticated ? (
              <>
                {role === 'ADMIN' && (
                  <>
                    <li>
                      <NavLink 
                        to="/admin/dashboard" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <LayoutDashboard size={15} />
                        Overview
                      </NavLink>
                    </li>
                    <li>
                      <NavLink 
                        to="/admin/monitoring" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <Users size={15} />
                        Student Monitoring
                      </NavLink>
                    </li>
                    <li>
                      <NavLink 
                        to="/admin/feedback" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <MessageSquare size={15} />
                        Feedback Management
                      </NavLink>
                    </li>
                    <li>
                      <NavLink 
                        to="/admin/exams/create" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <PlusCircle size={15} />
                        Create Exam
                      </NavLink>
                    </li>
                  </>
                )}

                {role === 'STUDENT' && (
                  <>
                    <li>
                      <NavLink 
                        to="/student/dashboard" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <LayoutDashboard size={15} />
                        Dashboard
                      </NavLink>
                    </li>
                    <li>
                      <NavLink 
                        to="/student/exams" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <FileText size={15} />
                        Available Exams
                      </NavLink>
                    </li>
                    <li>
                      <NavLink 
                        to="/student/feedback" 
                        className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                      >
                        <MessageSquare size={15} />
                        My Feedback
                      </NavLink>
                    </li>
                  </>
                )}

                {/* Operator Profile Badge */}
                <li className="user-profile-badge">
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontFamily: 'var(--font-mono)' }}>
                    <span className={`led-dot ${role === 'ADMIN' ? 'amber' : 'orange'}`} />
                    <span style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-primary)' }}>
                      {user?.username}
                    </span>
                  </div>

                  <span className={`role-badge ${role === 'ADMIN' ? 'admin' : 'student'}`}>
                    {role}
                  </span>

                  <button 
                    onClick={handleLogout} 
                    className="btn btn-secondary btn-sm"
                    title="Terminate Session"
                  >
                    <LogOut size={13} />
                    Logout
                  </button>
                </li>
              </>
            ) : (
              <>
                {/* Public Landing Navigation */}
                <li>
                  <button 
                    type="button" 
                    onClick={() => scrollToSection('platform')} 
                    className="nav-link"
                    style={{ background: 'transparent', border: 'none', cursor: 'pointer' }}
                  >
                    Platform
                  </button>
                </li>
                <li>
                  <button 
                    type="button" 
                    onClick={() => scrollToSection('features')} 
                    className="nav-link"
                    style={{ background: 'transparent', border: 'none', cursor: 'pointer' }}
                  >
                    Features
                  </button>
                </li>
                <li>
                  <button 
                    type="button" 
                    onClick={() => scrollToSection('how-it-works')} 
                    className="nav-link"
                    style={{ background: 'transparent', border: 'none', cursor: 'pointer' }}
                  >
                    How It Works
                  </button>
                </li>
                <li>
                  <button 
                    type="button" 
                    onClick={() => scrollToSection('about')} 
                    className="nav-link"
                    style={{ background: 'transparent', border: 'none', cursor: 'pointer' }}
                  >
                    About
                  </button>
                </li>

                <li style={{ marginLeft: '0.5rem', display: 'flex', gap: '0.5rem' }}>
                  <NavLink 
                    to="/login" 
                    className={({ isActive }) => `btn btn-secondary btn-sm ${isActive ? 'active' : ''}`}
                  >
                    Login
                  </NavLink>
                  <Link to="/signup" className="btn btn-primary btn-sm">
                    Get Started
                  </Link>
                </li>
              </>
            )}
          </ul>
        </nav>
      </div>
    </header>
  );
}
