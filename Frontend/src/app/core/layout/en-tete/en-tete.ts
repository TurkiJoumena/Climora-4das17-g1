import { Component, ElementRef, HostListener, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { filter, map } from 'rxjs';

import { Icone } from '../../../shared/ui/icone/icone';
import { Session } from '../../auth/session';
import { MENU_ADMIN, MENU_PRINCIPAL } from '../../navigation';

@Component({
  selector: 'app-en-tete',
  imports: [RouterLink, RouterLinkActive, Icone],
  templateUrl: './en-tete.html',
  styleUrl: './en-tete.scss',
})
export class EnTete {
  private readonly router = inject(Router);
  private readonly hote = inject<ElementRef<HTMLElement>>(ElementRef);

  protected readonly menuPrincipal = MENU_PRINCIPAL;
  protected readonly menuAdmin = MENU_ADMIN;
  protected readonly menuOuvert = signal(false);
  protected readonly compteOuvert = signal(false);
  protected readonly session = inject(Session);

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map((e) => e.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  protected readonly dansAdmin = computed(() => this.url().startsWith('/admin'));

  basculerMenu(): void {
    this.compteOuvert.set(false);
    this.menuOuvert.update((ouvert) => !ouvert);
  }

  basculerCompte(): void {
    this.menuOuvert.set(false);
    this.compteOuvert.update((ouvert) => !ouvert);
  }

  fermerMenu(): void {
    this.menuOuvert.set(false);
    this.compteOuvert.set(false);
  }

  seDeconnecter(): void {
    this.fermerMenu();
    this.session.seDeconnecter();
  }

  // ferme les menus au clic ailleurs ou avec echap
  @HostListener('document:click', ['$event'])
  clicAilleurs(event: MouseEvent): void {
    if (!this.hote.nativeElement.contains(event.target as Node)) {
      this.fermerMenu();
    }
  }

  @HostListener('document:keydown.escape')
  touchEchap(): void {
    this.fermerMenu();
  }
}
