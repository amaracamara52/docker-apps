import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { TokenStorageService } from 'src/app/core/services/token-storage.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  passwordForm!: FormGroup;
  submitted = false;
  isLoading = false;
  message = '';
  type: 'success' | 'danger' | '' = '';

  fieldTextTypeOld = false;
  fieldTextTypeNew = false;
  fieldTextTypeConfirm = false;

  imagePreview: string | ArrayBuffer | null = null;
  selectedFile: File | null = null;

  private currentUserUuid: string | null = null;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private tokenStorageService: TokenStorageService,
  ) {}

  ngOnInit(): void {
    this.passwordForm = this.fb.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    }, { validators: this.passwordsMatch });

    const currentUser = this.tokenStorageService.getUser();
    this.currentUserUuid = currentUser?.uuid || currentUser?.id || null;
  }

  get f() { return this.passwordForm.controls; }

  toggleFieldTextType(which: 'old' | 'new' | 'confirm') {
    if (which === 'old') this.fieldTextTypeOld = !this.fieldTextTypeOld;
    if (which === 'new') this.fieldTextTypeNew = !this.fieldTextTypeNew;
    if (which === 'confirm') this.fieldTextTypeConfirm = !this.fieldTextTypeConfirm;
  }

  passwordsMatch(group: FormGroup) {
    const newPass = group.get('newPassword')?.value;
    const confirm = group.get('confirmPassword')?.value;
    return newPass === confirm ? null : { mismatch: true };
  }

  submitPassword() {
    this.submitted = true;
    this.message = '';
    this.type = '';

    if (!this.currentUserUuid || this.passwordForm.invalid) return;

    this.isLoading = true;
    const params = new HttpParams()
      .set('oldPassword', this.f['oldPassword'].value)
      .set('newPassword', this.f['newPassword'].value);

    this.http.put(`/api/utilisateurs/${this.currentUserUuid}/password`, params)
      .subscribe({
        next: () => {
          this.isLoading = false;
          this.type = 'success';
          this.message = 'Mot de passe modifié avec succès';
          this.passwordForm.reset();
          this.submitted = false;
        },
        error: (err) => {
          this.isLoading = false;
          this.type = 'danger';
          this.message = err?.error?.message || 'Une erreur est survenue';
        }
      });
  }

  onFileChange(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;
    this.selectedFile = input.files[0];

    const reader = new FileReader();
    reader.onload = () => this.imagePreview = reader.result;
    reader.readAsDataURL(this.selectedFile);
  }

  uploadPhoto() {
    if (!this.selectedFile || !this.currentUserUuid) return;
    const formData = new FormData();
    formData.append('file', this.selectedFile);

    this.http.post(`/api/utilisateurs/${this.currentUserUuid}/photo`, formData)
      .subscribe({
        next: () => {
          this.type = 'success';
          this.message = 'Photo mise à jour';
        },
        error: () => {
          this.type = 'danger';
          this.message = 'Erreur lors du chargement de la photo';
        }
      });
  }
}



