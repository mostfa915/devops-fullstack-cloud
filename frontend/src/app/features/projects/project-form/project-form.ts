import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  ProjectService,
  Project,
  ProjectStatus
} from '../../../core/services/project';

@Component({
  selector: 'app-project-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './project-form.html',
  styleUrl: './project-form.scss'
})
export class ProjectForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly projectService = inject(ProjectService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);


  projectId: number | null = null;
  isEditMode = false;
  loading = false;
  saving = false;
  errorMessage = '';

  projectForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(1000)]],
    status: ['TODO' as ProjectStatus, Validators.required]
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');

    if (id) {
      this.projectId = Number(id);
      this.isEditMode = true;
      this.loadProject();
    }
  }

  loadProject(): void {
    if (this.projectId === null) {
      return;
    }

    this.loading = true;
    this.cdr.markForCheck();

    this.projectService.getById(this.projectId).subscribe({
      next: (project: Project) => {
        this.projectForm.patchValue({
          name: project.name,
          description: project.description,
          status: project.status as ProjectStatus
        });
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Erreur chargement projet:', error);
        this.errorMessage = 'Impossible de charger ce projet.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  onSubmit(): void {
    if (this.projectForm.invalid) {
      this.projectForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const request = this.projectForm.getRawValue();

    const operation = this.isEditMode && this.projectId !== null
      ? this.projectService.update(this.projectId, request)
      : this.projectService.create(request);

    operation.subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/projects']);
      },
      error: () => {
        this.saving = false;
        this.errorMessage = 'Une erreur est survenue lors de l’enregistrement.';
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/projects']);
  }
}
