import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { NgbAlertModule } from '@ng-bootstrap/ng-bootstrap';
// Login Auth
import { environment } from '../../../environments/environment';
import { AuthenticationService } from '../../core/services/auth.service';
import { AuthfakeauthenticationService } from '../../core/services/authfake.service';
import { first } from 'rxjs/operators';
import { ToastService } from './toast-service';
import { Store } from '@ngrx/store';
import { login } from 'src/app/store/Authentication/authentication.actions';
import { jwtDecode } from "jwt-decode";
import { TokenStorageService } from 'src/app/core/services/token-storage.service';
import { UtilisateurService } from 'src/services/utilisateur.service';
import { Utilisateur } from 'src/models/Utilisateur';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})

/**
 * Login Component
 */
export class LoginComponent implements OnInit {

 // Login Form
 loginForm!: UntypedFormGroup;
 submitted = false;
 isLoading = false;
 fieldTextType!: boolean;
 error = '';
 returnUrl!: string;

 toast!: false;
 isBlocked: boolean = false;

 // set the current year
 year: number = new Date().getFullYear();
 messageError: string = "";
  message: string ="";
  type: string = "danger";

 constructor(private formBuilder: UntypedFormBuilder,private authenticationService: AuthenticationService,private router: Router,
   private authFackservice: AuthfakeauthenticationService, private route: ActivatedRoute, public toastService: ToastService,
   private store: Store,private tokenStorageService: TokenStorageService,private utilisateurService:UtilisateurService) {
     // redirect to home if already logged in
     if (this.authenticationService.currentUserValue) {
       this.router.navigate(['/']);
     }
    }

 ngOnInit(): void {
   
   /**
    * Form Validatyion
    */
    this.loginForm = this.formBuilder.group({
     email: ['', [Validators.required, Validators.email]],
     password: ['', [Validators.required]],
   });
   // get return url from route parameters or default to '/'
   // this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/';
 }

 // convenience getter for easy access to form fields
 get f() { return this.loginForm.controls; }

 /**
  * Form submit
  */
  onSubmit() {
   this.submitted = true;
   this.message = ''; // Reset message
   
   // Stop here if form is invalid
   if (this.loginForm.invalid) {
     return;
   }
   
   this.isLoading = true;
   
   this.authenticationService.login(this.f['email'].value, this.f['password'].value).subscribe({
     next: (data: any) => {
       this.isLoading = false;
       
       if (data.token != null) {
         sessionStorage.setItem('toast', 'true');
         const decodedHeader = jwtDecode(data.token);
         sessionStorage.setItem('currentUser', JSON.stringify(decodedHeader.sub));
         this.tokenStorageService.saveRole(decodedHeader.aud);
         sessionStorage.setItem('token', data.token);
         
         // Navigation basée sur le rôle
         this.navigateByRole();
       } else {
         this.message = data.data || 'Erreur de connexion';
         this.toastService.show(this.message, { classname: 'bg-danger text-white', delay: 15000 });
       }
     },
     error: (error: any) => {
       this.isLoading = false;
       this.submitted = false;
       
       if (error === "Login failed") {
         this.message = "Nom d'utilisateur ou mot de passe incorrect";
       } else {
         this.message = "Erreur de connexion. Veuillez réessayer.";
       }
     }
   });
 }
 
 /**
  * Navigation basée sur le rôle utilisateur
  */
 private navigateByRole(): void {
   const role = this.tokenStorageService.getRole();
   
   switch (role) {
     case "DECLARANT":
     case "DG":
       this.router.navigate(['/dashboard-dg']);
       break;
     case "DOUANE":
       this.router.navigate(['/douane/scanner']);
       break;
     case "CHEF_LIVREUR":
       this.router.navigate(['/stats']);
       break;
     case "ADMIN":
       this.router.navigate(['/douane/utilisateur']);
       break;
     default:
       this.router.navigate(['/']);
       break;
   }
 }

 /**
  * Password Hide/Show
  */
 toggleFieldTextType() {
   this.fieldTextType = !this.fieldTextType;
 }

 /**
  * Check if email or phone exists
  */
 checkEmailOrPhone() {
   const emailValue = this.loginForm.controls['email'].value;
   
   // Reset message when field is empty
   if (!emailValue || emailValue.trim() === '') {
     this.message = '';
     return;
   }
   
   let utilisateur = new Utilisateur();
   this.utilisateurService.getEmailOrPhone(emailValue).subscribe({
     next: (data: any) => {
       utilisateur = data;
       
       if (utilisateur != null) {
         this.isBlocked = utilisateur.enabled;
         if (!this.isBlocked) {
           this.message = `L'utilisateur ${emailValue} est bloqué`;
         } else {
           this.message = '';
         }
       } else {
         this.message = `L'utilisateur ${emailValue} n'existe pas`;
       }
     },
     error: (error: any) => {
       console.error('Erreur lors de la vérification de l\'utilisateur:', error);
       this.message = `L'utilisateur ${emailValue} n'existe pas`;
     }
   });
 }
}
