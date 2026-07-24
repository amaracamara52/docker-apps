import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AffectationConteneur } from 'src/models/AffectationConteneur';
import { ConteneurService } from 'src/services/conteneur.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-resultat-scanner',
  templateUrl: './resultat-scanner.component.html',
  styleUrl: './resultat-scanner.component.scss'
})
export class ResultatScannerComponent implements OnInit {
  reference:any;
  resultat = new AffectationConteneur();
  generating:boolean = false;
   
  constructor(private route: ActivatedRoute,private affectationService:ConteneurService){}
  ngOnInit(): void {
    this.reference = this.route.snapshot.paramMap.get('reference');
    console.log(this.reference)
    this.getResultat(this.reference);
  }

  getResultat(reference:string){
    this.affectationService.getByScan(reference).subscribe(res => {
      console.log(res)
      this.resultat = res
    })
  }


  printDetails(): void {
    window.print();
  }

  exportToPDF(): void {
    // Implement PDF export functionality
    console.log('Exporting to PDF...');
  }

  constationDeSortie(){
    this.affectationService.constationDeSortie(this.resultat.numero).subscribe(res => {
       let timerInterval: any;
          Swal.fire({
            title: `Constation de sortie approuve avec success`,
            icon: 'success',
            timer: 2000,
            timerProgressBar: true,
            willClose: () => {
              clearInterval(timerInterval);
            },
          }).then(() => {
             this.getResultat(this.resultat.numero);
          })
    })
  }
}
