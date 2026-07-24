declare var Chart: any;

// Configuration par défaut pour tous les graphiques
export const defaultChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'top' as const,
      labels: {
        usePointStyle: true,
        padding: 20,
        font: { size: 12, weight: 'bold' as const }
      }
    },
    tooltip: {
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      titleColor: '#ffffff',
      bodyColor: '#ffffff',
      cornerRadius: 10,
      displayColors: true,
      intersect: false,
      mode: 'index' as const
    }
  }
};

// Couleurs pour les datasets
export const datasetColors = {
  conteneurs: {
    backgroundColor: 'rgba(37, 99, 235, 0.1)',
    borderColor: '#2563eb',
    pointBackgroundColor: '#2563eb',
    pointBorderColor: '#ffffff'
  },
  colis: {
    backgroundColor: 'rgba(16, 185, 129, 0.1)',
    borderColor: '#10b981',
    pointBackgroundColor: '#10b981',
    pointBorderColor: '#ffffff'
  },
  performance: {
    backgroundColor: 'rgba(139, 92, 246, 0.1)',
    borderColor: '#8b5cf6',
    pointBackgroundColor: '#8b5cf6',
    pointBorderColor: '#ffffff'
  }
};

// Couleurs pour les destinations
export const destinationColors = [
  { border: '#2563eb', bg: 'rgba(37, 99, 235, 0.1)' },    // Bleu
  { border: '#10b981', bg: 'rgba(16, 185, 129, 0.1)' },   // Vert
  { border: '#f59e0b', bg: 'rgba(245, 158, 11, 0.1)' },   // Orange
  { border: '#ef4444', bg: 'rgba(239, 68, 68, 0.1)' },    // Rouge
  { border: '#8b5cf6', bg: 'rgba(139, 92, 246, 0.1)' },   // Violet
  { border: '#06b6d4', bg: 'rgba(6, 182, 212, 0.1)' }     // Cyan
];

export default {
  defaultChartOptions,
  datasetColors,
  destinationColors
};