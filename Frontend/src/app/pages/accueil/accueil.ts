import { Component } from '@angular/core';

import { BlocVillesSuivies } from '../../features/ms1-localisation/front-office/bloc-villes-suivies/bloc-villes-suivies';
import { BlocStation } from '../../features/ms2-stations-sources/front-office/bloc-station/bloc-station';
import { BlocMeteoActuelle } from '../../features/ms3-meteo-actuelle/front-office/bloc-meteo-actuelle/bloc-meteo-actuelle';
import { BlocAlerte } from '../../features/ms4-alertes-notifications/front-office/bloc-alerte/bloc-alerte';
import { BlocAujourdhui } from '../../features/ms5-previsions/front-office/bloc-aujourdhui/bloc-aujourdhui';
import { BlocSemaine } from '../../features/ms5-previsions/front-office/bloc-semaine/bloc-semaine';
import { BlocMeilleurMoment } from '../../features/ms6-planificateur-activites/front-office/bloc-meilleur-moment/bloc-meilleur-moment';
import { BlocSignalements } from '../../features/ms7-signalements/front-office/bloc-signalements/bloc-signalements';

// la page d'accueil ne fait que placer les blocs, chaque bloc est dans le dossier de son microservice
@Component({
  selector: 'app-accueil',
  imports: [
    BlocVillesSuivies,
    BlocStation,
    BlocMeteoActuelle,
    BlocAlerte,
    BlocAujourdhui,
    BlocSemaine,
    BlocMeilleurMoment,
    BlocSignalements,
  ],
  templateUrl: './accueil.html',
  styleUrl: './accueil.scss',
})
export class Accueil {}
