import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ProjectService, Project } from '../../../core/services/project';
import { Auth } from '../../../core/services/auth';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly projectService = inject(ProjectService);
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  projects: Project[] = [];
  loading = true;
  errorMessage = '';

  get totalProjects(): number {
    return this.projects.length;
  }

  get todoProjects(): number {
    return this.projects.filter(p => p.status === 'TODO').length;
  }

  get inProgressProjects(): number {
    return this.projects.filter(p => p.status === 'IN_PROGRESS').length;
  }

  get doneProjects(): number {
    return this.projects.filter(p => p.status === 'DONE').length;
  }

  get userEmail(): string {
    return this.auth.getUser()?.email ?? '';
  }

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.loading = true;
    this.projectService.getAll().subscribe({
      next: (projects) => {
        this.projects = projects;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.errorMessage = 'Impossible de charger les projets.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
