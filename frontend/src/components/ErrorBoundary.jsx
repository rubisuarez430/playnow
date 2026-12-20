import { Component } from 'react';

/**
 * Catches errors while drawing a screen, so the user sees a friendly
 * message instead of a blank page, and can go back to the start.
 */
export default class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  componentDidCatch(error, info) {
    console.error('Error en la interfaz de PlayNow', error, info?.componentStack);
  }

  render() {
    if (!this.state.hasError) return this.props.children;
    return (
      <div className="card crash" role="alert">
        <h2>Algo salió mal en esta pantalla</h2>
        <p className="mt-1 text-muted">Tus datos están a salvo. Vuelve al inicio o recarga la página para continuar.</p>
        <div className="mt-1" style={{ display: 'flex', gap: '.6rem', justifyContent: 'center' }}>
          <a className="btn btn--primary" href={import.meta.env.BASE_URL}>Ir al inicio</a>
          <button className="btn btn--outline" onClick={() => window.location.reload()}>Recargar</button>
        </div>
      </div>
    );
  }
}
