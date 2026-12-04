import { Component, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: false,
  styleUrl: './app.component.css',
  templateUrl: './app.component.html',
})
export class AppComponent implements OnInit {
  readonly showAppShell = signal(true);
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  constructor() {
    const router = this.router;
    this.showAppShell.set(!router.url.startsWith('/auth'));
    router.events
      .pipe(
        filter((event) => event instanceof NavigationEnd),
        takeUntilDestroyed(),
      )
      .subscribe((event) => {
        this.showAppShell.set(!event.urlAfterRedirects.startsWith('/auth'));
      });
  }

  ngOnInit(): void {
    this.auth.restoreSession();
  }

  signOut(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/auth/login');
  }
}
