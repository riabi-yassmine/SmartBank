
import {
  Component,
  ElementRef,
  OnDestroy,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { Chart, registerables } from 'chart.js';

import {
  ForecastService,
  ForecastSummary,
} from '../../core/services/forecast.service';
import { httpErrorMessage } from '../../core/utils/http-error';

Chart.register(...registerables);

@Component({
  selector: 'app-forecast',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './forecast.html',
  styleUrl: './forecast.css',
})
export class Forecast implements OnDestroy {

  private forecastService = inject(ForecastService);

  forecast = signal<ForecastSummary | null>(null);
  loading = signal(true);
  error = signal('');

  private forecastCanvas =
    viewChild<ElementRef<HTMLCanvasElement>>('forecastCanvas');

  private forecastChart?: Chart;

  constructor() {
    // Création et actualisation du graphique
    effect(() => {
      const canvas = this.forecastCanvas();
      const data = this.forecast();

      this.forecastChart?.destroy();
      this.forecastChart = undefined;

      if (!canvas || !data || data.forecasts.length === 0) {
        return;
      }

      const labels = data.forecasts.map(point => {
        const [year, month] = point.month.split('-');
        const date = new Date(Number(year), Number(month) - 1);

        return date.toLocaleDateString('fr-FR', {
          month: 'long',
          year: 'numeric',
        });
      });

      const values = data.forecasts.map(
        point => point.predictedBalance
      );

      this.forecastChart = new Chart(canvas.nativeElement, {
        type: 'line',

        data: {
          labels,
          datasets: [
            {
              label: 'Solde prévisionnel',
              data: values,
              borderColor: '#167D8D',
              backgroundColor: 'rgba(22, 125, 141, 0.12)',
              tension: 0.3,
              pointRadius: 5,
              pointBackgroundColor: '#167D8D',
              fill: true,
            },
          ],
        },

        options: {
          responsive: true,
          maintainAspectRatio: false,

          plugins: {
            legend: {
              display: true,
            },
          },

          scales: {
            x: {
              grid: {
                display: false,
              },
            },

            y: {
              beginAtZero: false,
              ticks: {
                callback: value => `${value} TND`,
              },
            },
          },
        },
      });
    });
  }

  async ngOnInit(): Promise<void> {
    await this.loadForecast();
  }

  async loadForecast(): Promise<void> {
    this.loading.set(true);
    this.error.set('');

    try {
      this.forecast.set(await this.forecastService.load());
    } catch (err) {
      this.forecast.set(null);
      this.error.set(
        httpErrorMessage(err, 'Impossible de récupérer les prévisions. Veuillez réessayer.')
      );
    }

    this.loading.set(false);
  }

  ngOnDestroy(): void {
    this.forecastChart?.destroy();
  }
}
