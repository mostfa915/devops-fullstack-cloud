import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ProjectService, Project } from '../../../core/services/project';
import { Auth } from '../../../core/services/auth';

@Component({
  selector: 'app-project-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './project-list.html',
  styleUrl: './project-list.scss'
})
export class ProjectList implements OnInit {
  private readonly projectService = inject(ProjectService);
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  projects: Project[] = [];
  loading = true;
  errorMessage = '';
  successMessage = '';

  get isAdmin(): boolean {
    return this.auth.isAdmin();
  }

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.loading = true;
    this.errorMessage = '';

    this.projectService.getAll().subscribe({
      next: (projects) => {
        this.projects = projects;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Erreur chargement projets:', error);
        this.errorMessage = 'Impossible de charger les projets.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  deleteProject(project: Project): void {
    if (!this.isAdmin) {
      return;
    }

    if (!confirm(`Voulez-vous vraiment supprimer le projet "${project.name}" ?`)) {
      return;
    }

    this.projectService.delete(project.id).subscribe({
      next: () => {
        this.projects = this.projects.filter(p => p.id !== project.id);
        this.successMessage = 'Projet supprimé avec succès.';
      },
      error: () => {
        this.errorMessage = 'Erreur lors de la suppression du projet.';
      }
    });
  }

  editProject(id: number): void {
    this.router.navigate(['/projects', id, 'edit']);
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }

  statusLabel(status: string): string {
    const labels: Record<string, string> = {
      TODO: 'À faire',
      IN_PROGRESS: 'En cours',
      DONE: 'Terminé'
    };

    return labels[status] ?? status;
  }
}
