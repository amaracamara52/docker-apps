import { Component, Input, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { ConteneurService } from 'src/services/conteneur.service';

@Component({
  selector: 'app-result-modal',
  templateUrl: './result-modal.component.html',
  styleUrl: './result-modal.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ResultModalComponent {
  @Input() qrResult!: string;
  isJson: boolean = false;
  parsedObject: any = null;
  parsedEntries: Array<{ key: string; value: any }> = [];

  constructor(public activeModal: NgbActiveModal,private affectationService:ConteneurService, private cdr: ChangeDetectorRef) {}

  ngOnChanges(): void {
    this.prepareParsedData();
  }

  ngOnInit(): void {
    this.prepareParsedData();
  }

  private prepareParsedData(): void {
    this.isJson = false;
    this.parsedObject = null;
    this.parsedEntries = [];
    if (!this.qrResult) return;
    try {
      const result = JSON.parse(this.qrResult);
      if (typeof result === 'object' && result !== null) {
        this.isJson = true;
        this.parsedObject = result;
        const entries = Object.entries(result) as Array<[string, any]>;
        this.parsedEntries = entries.map(([key, value]) => ({ key, value }));
      }
    } catch {}
    this.cdr.markForCheck();
  }

  trackByKey(index: number, item: { key: string; value: any }): string {
    return item.key;
  }

  getAffectation(reference:string){
    this.affectationService.getByScan(reference).subscribe(res => {
      console.log(res)
    })
  }
}
