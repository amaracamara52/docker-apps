import { Component, Input, OnInit, Optional } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BonSortie } from 'src/models/BonSortie';
import { BonSortieComponent } from '../bon-sortie/bon-sortie.component';
import { ScheduleService } from 'src/services/schedule.service';
import { DetailBonSortie } from 'src/models/DetailBonSortie';

@Component({
  selector: 'app-info-bon-sortie',
  templateUrl: './info-bon-sortie.component.html',
  styleUrl: './info-bon-sortie.component.scss'
})
export class InfoBonSortieComponent implements OnInit {
  bonSortieForm: FormGroup;
  @Input() childProperty = "";

  
  conteneurs = [
    { numero: 'C001', declaration: 'D12345', liquidation: 10000, type: '40FT', colis: 50, poidsBrut: 1200, numeroBl: 'BL9876' },
    { numero: 'C002', declaration: 'D67890', liquidation: 8000, type: '20FT', colis: 30, poidsBrut: 800, numeroBl: 'BL5432' }
  ];
  detailBonSortie:DetailBonSortie[] = [];

  constructor(private fb: FormBuilder,private scheduleService: ScheduleService,@Optional() private parent: BonSortieComponent) {
    this.bonSortieForm = this.fb.group({
      numeroBonSortie: [{ value: 'BS2024001', disabled: true }],
      dateEmission: [{ value: '2025-02-05', disabled: true }],
      agentAffecte: [{ value: 'Jean Dupont', disabled: true }]
    });

   
  }
  ngOnInit(): void {
    console.log(this.childProperty)

    this.getBonSortie()
   // this.getDetailBonsortie()
    
  }


  getBonSortie(){
    let value = sessionStorage.getItem('reference');
    console.log(typeof value)
    this.scheduleService.getBonSortie(value).subscribe(res => {
     // this. = res;
      // this.bonSortieForm.patchValue({
      //   numeroBonSortie: res.numeroBonSortie,
      //   dateEmission:   res.dateSortie
      // })
    })
  }

  getDetailBonsortie(){
    let ref = sessionStorage.getItem('reference');

    // if (ref) {
    //   const value = JSON.parse(ref);
    //   console.log(typeof value)
    //   this.scheduleService.getDetailBonSortie(value).subscribe(res => {
    //     this.detailBonSortie = res;
    //     console.log(res)
    //   })
    // }
  }


}
