import { Component, Input } from '@angular/core';
import { AffectationConteneur } from 'src/models/AffectationConteneur';

@Component({
  selector: 'app-detail-container-appure',
  templateUrl: './detail-container-appure.component.html',
  styleUrl: './detail-container-appure.component.scss'
})
export class DetailContainerAppureComponent {
   @Input() childProperty:AffectationConteneur = new AffectationConteneur()
     
}
