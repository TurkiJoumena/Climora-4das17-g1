// code affiche dans le guide, a copier dans vos pages
export const EXEMPLES = {
  boutons: `<button type="button" class="btn btn-primaire">Ajouter une source</button>
<button type="button" class="btn btn-secondaire">Activer</button>
<button type="button" class="btn btn-discret">Annuler</button>
<button type="button" class="btn-icone" aria-label="Modifier">
  <app-icone nom="crayon" [taille]="18" />
</button>
<button type="button" class="btn-icone btn-icone--danger" aria-label="Supprimer">
  <app-icone nom="poubelle" [taille]="18" />
</button>`,

  badges: `<span class="badge badge-succes">Active</span>
<span class="badge badge-info">Disponible</span>
<span class="badge badge-attention">Dégradée</span>
<span class="badge badge-neutre">Désactivée</span>
<span class="badge badge-danger">Erreur</span>`,

  enTete: `<app-en-tete-page titre="Sources et stations" description="Une phrase qui explique la page.">
  <a routerLink="nouvelle" class="btn btn-primaire">Ajouter une source</a>
</app-en-tete-page>`,

  tableau: `<div class="tableau-conteneur">
  <table class="tableau">
    <thead>
      <tr>
        <th scope="col">Source</th>
        <th scope="col">Statut</th>
        <th scope="col"><span class="sr-only">Actions</span></th>
      </tr>
    </thead>
    <tbody>
      @for (source of sources(); track source.id) {
        <tr>
          <td>
            {{ source.nom }}
            <span class="tableau__secondaire">{{ source.urlApi }}</span>
          </td>
          <td><span class="badge badge-succes">Active</span></td>
          <td>
            <div class="tableau__actions">
              <button type="button" class="btn btn-secondaire">Activer</button>
            </div>
          </td>
        </tr>
      }
    </tbody>
  </table>
</div>`,

  formulaire: `<form class="formulaire" [formGroup]="form" (ngSubmit)="enregistrer()">
  <div class="champ">
    <label for="nom" class="champ__label">Nom de la source</label>
    <input id="nom" class="champ__controle" formControlName="nom" />
    @if (form.controls.nom.invalid && form.controls.nom.touched) {
      <p class="champ__erreur">Le nom est obligatoire.</p>
    }
  </div>

  <fieldset class="choix">
    <legend>Type de données</legend>
    <div class="choix__cartes">
      <label class="choix__carte">
        <input type="radio" value="OBSERVATION" formControlName="typeDonnees" />
        <span>
          <span class="choix__titre">Observation</span>
          <span class="choix__description">La météo actuelle.</span>
        </span>
      </label>
    </div>
  </fieldset>

  <div class="formulaire__actions">
    <button type="submit" class="btn btn-primaire">Enregistrer</button>
    <a routerLink=".." class="btn btn-discret">Annuler</a>
  </div>
</form>`,

  erreur: `// dans le composant
protected readonly erreur = signal<ApiErreur | null>(null);

enregistrer(): void {
  this.service.creer(this.form.getRawValue()).subscribe({
    next: () => this.toasts.succes('Source ajoutée.'),
    error: (e: ApiErreur) => this.erreur.set(e),
  });
}

<!-- dans le html -->
@if (erreur(); as e) {
  <app-alerte-erreur [erreur]="e" titre="La source n'a pas été ajoutée" />
}`,

  toast: `private readonly toasts = inject(ToastService);

this.toasts.succes('Station supprimée.');
this.toasts.erreur("La station n'a pas été supprimée.");`,

  service: `@Injectable({ providedIn: 'root' })
export class SourceService {
  private readonly http = inject(HttpClient);

  // adresse relative : le proxy l'envoie a la gateway (8080)
  lister() {
    return this.http.get<Source[]>('/api/sources');
  }
}`,

  icone: `<app-icone nom="plus" [taille]="18" />`,

  aFaire: `<app-a-faire responsable="Ala (MS2)" api="/api/sources">
  <ul><li>Ce qui reste à faire sur cette page.</li></ul>
</app-a-faire>`,
};
