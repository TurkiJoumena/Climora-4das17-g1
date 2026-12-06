import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-pied-de-page',
  imports: [RouterLink],
  template: `
    <footer class="pied">
      <div class="conteneur pied__ligne">
        <p>Données météo : AviationWeather.gov (NOAA), Open-Meteo et MET Norway, sous licence CC BY 4.0.</p>
        <p>Climora, équipe Butterflies, ESPRIT 4DAS17. <a routerLink="/guide">Guide des composants</a></p>
      </div>
    </footer>
  `,
  styles: `
    .pied {
      border-top: 1px solid var(--c-bord);
    }

    .pied__ligne {
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
      gap: 8px 24px;
      padding-block: 20px 32px;
      font-size: 13px;
      color: var(--c-texte-doux);
    }
  `,
})
export class PiedDePage {}
