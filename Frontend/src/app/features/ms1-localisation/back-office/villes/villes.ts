import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ToastService } from '@core/toasts/toast.service';
import { versApiErreur } from '@core/api/api-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

import { Ms1Service, Ville, VillePayload } from '../../services/ms1.service';

@Component({
  selector: 'app-villes',
  imports: [FormsModule, EnTetePage],
  templateUrl: './villes.html',
})
export class Villes implements OnInit {
  private readonly ms1Service = inject(Ms1Service);
  private readonly toast = inject(ToastService);

  readonly villes = signal<Ville[]>([]);
  readonly chargement = signal(false);
  readonly enregistrement = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly villeEnEdition = signal<number | null>(null);

  formulaire = {
    name: '',
    country: '',
    latitude: 0,
    longitude: 0,
    timezone: '',
  };

  ngOnInit(): void {
    this.chargerVilles();
  }

  chargerVilles(): void {
    this.chargement.set(true);
    this.erreur.set(null);

    // Le paramètre nom vide permet de récupérer toutes les villes.
    this.ms1Service.rechercherVilles('').subscribe({
      next: (villes) => {
        this.villes.set(villes);
        this.chargement.set(false);
      },
      error: (erreur) => {
        this.erreur.set(versApiErreur(erreur).message);
        this.chargement.set(false);
      },
    });
  }

  enregistrerVille(): void {
    const ville: VillePayload = {
      name: this.formulaire.name.trim(),
      country: this.formulaire.country.trim(),
      latitude: Number(this.formulaire.latitude),
      longitude: Number(this.formulaire.longitude),
      timezone: this.formulaire.timezone.trim() || null,
    };

    if (
      !ville.name ||
      !ville.country ||
      !Number.isFinite(ville.latitude) ||
      !Number.isFinite(ville.longitude) ||
      ville.latitude < -90 ||
      ville.latitude > 90 ||
      ville.longitude < -180 ||
      ville.longitude > 180
    ) {
      this.toast.erreur('Vérifiez les informations saisies et les coordonnées géographiques.');
      return;
    }

    this.enregistrement.set(true);

    const id = this.villeEnEdition();

    const requete = id === null
      ? this.ms1Service.ajouterVille(ville)
      : this.ms1Service.modifierVille(id, ville);

    requete.subscribe({
      next: () => {
        this.toast.succes(
          id === null
            ? 'La ville a été ajoutée avec succès.'
            : 'La ville a été modifiée avec succès.',
        );

        this.annulerModification();
        this.chargerVilles();
        this.enregistrement.set(false);
      },
      error: (erreur) => {
        this.toast.erreur(versApiErreur(erreur).message);
        this.enregistrement.set(false);
      },
    });
  }

  commencerModification(ville: Ville): void {
    this.villeEnEdition.set(ville.id);

    this.formulaire = {
      name: ville.name,
      country: ville.country,
      latitude: ville.latitude,
      longitude: ville.longitude,
      timezone: ville.timezone ?? '',
    };
  }

  annulerModification(): void {
    this.villeEnEdition.set(null);

    this.formulaire = {
      name: '',
      country: '',
      latitude: 0,
      longitude: 0,
      timezone: '',
    };
  }

  supprimerVille(ville: Ville): void {
    const confirmation = window.confirm(
      `Voulez-vous vraiment supprimer la ville ${ville.name} ?`,
    );

    if (!confirmation) {
      return;
    }

    this.ms1Service.supprimerVille(ville.id).subscribe({
      next: () => {
        this.toast.succes(`${ville.name} a été supprimée.`);
        this.villes.update((liste) =>
          liste.filter((element) => element.id !== ville.id),
        );
      },
      error: (erreur) => {
        this.toast.erreur(versApiErreur(erreur).message);
      },
    });
  }
}
